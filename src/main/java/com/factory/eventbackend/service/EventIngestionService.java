package com.factory.eventbackend.service;

import com.factory.eventbackend.domain.EventEntity;
import com.factory.eventbackend.dto.BatchIngestResponse;
import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.repository.EventRepository;
import com.factory.eventbackend.util.HashUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EventIngestionService {

    private static final long MAX_DURATION_MS = 6 * 60 * 60 * 1000; // 6 hours
    private final EventRepository eventRepository;

    public EventIngestionService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public BatchIngestResponse ingestBatch(List<EventRequest> requests) {
        BatchIngestResponse response = new BatchIngestResponse();

        if (requests == null || requests.isEmpty()) {
            return response;
        }

        Instant now = Instant.now();
        Instant receivedTime = now;
        Instant futureCutoff = now.plus(Duration.ofMinutes(15));

        // Step 1: Validate and filter requests
        List<EventRequest> validRequests = new ArrayList<>();

        for (EventRequest request : requests) {
            if (request == null) {
                continue;
            }

            // Validation
            if (request.getEventId() == null || request.getEventId().isBlank()) {
                response.incrementRejected(null, "INVALID_EVENT_ID");
                continue;
            }

            if (request.getDurationMs() < 0 || request.getDurationMs() > MAX_DURATION_MS) {
                response.incrementRejected(request.getEventId(), "INVALID_DURATION");
                continue;
            }

            if (request.getEventTime() == null) {
                response.incrementRejected(request.getEventId(), "INVALID_EVENT_TIME");
                continue;
            }

            if (request.getEventTime().isAfter(futureCutoff)) {
                response.incrementRejected(request.getEventId(), "EVENT_TIME_IN_FUTURE");
                continue;
            }

            if (request.getMachineId() == null || request.getMachineId().isBlank()) {
                response.incrementRejected(request.getEventId(), "INVALID_MACHINE_ID");
                continue;
            }

            validRequests.add(request);
        }

        // Step 2: Group by eventId and keep the newest eventTime for each
        Map<String, EventRequest> newestByEventId = new HashMap<>();
        Map<String, Boolean> hadConflictingEventTimes = new HashMap<>();
        Map<String, Integer> sameTimeDuplicateCount = new HashMap<>();

        for (EventRequest request : validRequests) {
            String eventId = request.getEventId();

            if (!newestByEventId.containsKey(eventId)) {
                newestByEventId.put(eventId, request);
                hadConflictingEventTimes.put(eventId, false);
                sameTimeDuplicateCount.put(eventId, 0);
            } else {
                EventRequest existing = newestByEventId.get(eventId);

                // Check if they have the same eventTime
                if (request.getEventTime().equals(existing.getEventTime())) {
                    // Same eventTime - count as deduped
                    sameTimeDuplicateCount.put(eventId, sameTimeDuplicateCount.get(eventId) + 1);
                } else {
                    // Different eventTimes - this is a conflict
                    hadConflictingEventTimes.put(eventId, true);

                    // Keep the one with the newer eventTime
                    if (request.getEventTime().isAfter(existing.getEventTime())) {
                        newestByEventId.put(eventId, request);
                    }
                    // Older events are silently ignored (not counted)
                }
            }
        }

        // Step 3: Fetch existing events from DB
        Set<String> eventIdSet = newestByEventId.keySet();
        Map<String, EventEntity> existingMap = eventRepository
                .findAllByEventIdIn(new ArrayList<>(eventIdSet))
                .stream()
                .collect(Collectors.toMap(EventEntity::getEventId, e -> e));

        List<EventEntity> toSave = new ArrayList<>();

        // Step 4: Process each unique eventId
        for (Map.Entry<String, EventRequest> entry : newestByEventId.entrySet()) {
            EventRequest request = entry.getValue();
            String eventId = entry.getKey();
            boolean hadConflictingTimes = hadConflictingEventTimes.get(eventId);
            int numSameTimeDuplicates = sameTimeDuplicateCount.get(eventId);

            // Calculate payload hash
            StringBuilder payloadSb = new StringBuilder(64);
            payloadSb.append(request.getMachineId()).append('|')
                    .append(request.getDurationMs()).append('|')
                    .append(request.getDefectCount());
            String payloadHash = HashUtil.sha256(payloadSb.toString());

            EventEntity existing = existingMap.get(eventId);

            if (existing == null) {
                // New event - insert it
                EventEntity entity = new EventEntity(
                        request.getEventId(),
                        request.getEventTime(),
                        receivedTime,
                        request.getMachineId(),
                        request.getDurationMs(),
                        request.getDefectCount(),
                        payloadHash);

                toSave.add(entity);

                // If there were conflicting event times in batch, count as "updated" instead of
                // "accepted"
                if (hadConflictingTimes) {
                    response.incrementUpdated();
                } else {
                    response.incrementAccepted();
                }
            } else {
                // Event exists in DB - check if we should update

                // Older event must NOT override
                if (request.getEventTime().isBefore(existing.getEventTime())) {
                    response.incrementDeduped();
                    continue;
                }

                // Same time -> do not update (count as dedup)
                if (request.getEventTime().equals(existing.getEventTime())) {
                    response.incrementDeduped();
                    continue;
                }

                // Newer eventTime
                // If payload same, treat as dedup (no point updating)
                if (payloadHash.equals(existing.getPayloadHash())) {
                    response.incrementDeduped();
                    continue;
                }

                // Update newer + different payload
                EventEntity updated = new EventEntity(
                        request.getEventId(),
                        request.getEventTime(),
                        receivedTime,
                        request.getMachineId(),
                        request.getDurationMs(),
                        request.getDefectCount(),
                        payloadHash);

                existing.updateFrom(updated);
                toSave.add(existing);
                response.incrementUpdated();
            }

            // Count within-batch same-time duplicates as deduped
            // (e.g., if 2 identical events in batch, 1 is processed, 1 counted as dedup)
            // Conflicting duplicates (different eventTime) are NOT counted, just silently
            // ignored
            for (int i = 0; i < numSameTimeDuplicates; i++) {
                response.incrementDeduped();
            }
        }

        if (!toSave.isEmpty()) {
            eventRepository.saveAll(toSave);
        }

        return response;
    }
}
