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

        // ✅ One time reference values (fast + consistent)
        Instant now = Instant.now();
        Instant futureCutoff = now.plus(Duration.ofMinutes(15));

        // ✅ Deduplicate eventIds inside the request to reduce DB query load
        Set<String> eventIdSet = new HashSet<>();
        for (EventRequest r : requests) {
            if (r != null && r.getEventId() != null) {
                eventIdSet.add(r.getEventId());
            }
        }

        // ✅ Fetch existing events in ONE query
        List<EventEntity> existingEvents = eventRepository.findAllByEventIdIn(new ArrayList<>(eventIdSet));

        Map<String, EventEntity> existingMap = existingEvents.stream()
                .collect(Collectors.toMap(EventEntity::getEventId, e -> e));

        // ✅ Collect inserts and updates for batch flush
        List<EventEntity> toInsert = new ArrayList<>();
        List<EventEntity> toUpdate = new ArrayList<>();

        for (EventRequest request : requests) {

            if (request == null) {
                continue;
            }

            // 1) Validation (cheap checks first)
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

            // ✅ Use same receivedTime for this whole batch (fast)
            Instant receivedTime = now;

            // ✅ Build payload string using StringBuilder (less garbage than +)
            StringBuilder sb = new StringBuilder(128);
            sb.append(request.getEventId())
                    .append('|')
                    .append(request.getEventTime())
                    .append('|')
                    .append(request.getMachineId())
                    .append('|')
                    .append(request.getDurationMs())
                    .append('|')
                    .append(request.getDefectCount());

            String payloadHash = HashUtil.sha256(sb.toString());

            EventEntity existing = existingMap.get(request.getEventId());

            // 3) Insert new
            if (existing == null) {
                EventEntity entity = new EventEntity(
                        request.getEventId(),
                        request.getEventTime(),
                        receivedTime,
                        request.getMachineId(),
                        request.getDurationMs(),
                        request.getDefectCount(),
                        payloadHash
                );
                toInsert.add(entity);
                response.incrementAccepted();
                continue;
            }

            // 4) Dedup
            if (payloadHash.equals(existing.getPayloadHash())) {
                response.incrementDeduped();
                continue;
            }

            // 5) Update logic (receivedTime wins)
            // Note: since receivedTime==now, it will always be after previous receivedTime.
            // But we keep logic as-is for correctness.
            if (receivedTime.isAfter(existing.getReceivedTime())) {
                EventEntity updated = new EventEntity(
                        request.getEventId(),
                        request.getEventTime(),
                        receivedTime,
                        request.getMachineId(),
                        request.getDurationMs(),
                        request.getDefectCount(),
                        payloadHash
                );

                existing.updateFrom(updated);
                toUpdate.add(existing);
                response.incrementUpdated();
            } else {
                response.incrementDeduped();
            }
        }

        // ✅ Save inserts in one DB call
        if (!toInsert.isEmpty()) {
            eventRepository.saveAll(toInsert);
        }

        // ✅ Save updates in one DB call (if any)
        if (!toUpdate.isEmpty()) {
            eventRepository.saveAll(toUpdate);
        }

        return response;
    }
}
