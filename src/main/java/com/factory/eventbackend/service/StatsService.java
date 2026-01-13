package com.factory.eventbackend.service;

import com.factory.eventbackend.domain.EventEntity;
import com.factory.eventbackend.dto.TopDefectLineResult;
import com.factory.eventbackend.repository.EventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class StatsService {

    private final EventRepository eventRepository;

    public StatsService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public StatsResult calculateStats(String machineId, Instant start, Instant end) {

        List<EventEntity> events =
                eventRepository.findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
                        machineId, start, end
                );

        long eventsCount = events.size();

        long defectsCount = events.stream()
                .filter(e -> e.getDefectCount() >= 0)
                .mapToLong(EventEntity::getDefectCount)
                .sum();

        double windowHours =
                Duration.between(start, end).toSeconds() / 3600.0;

        double avgDefectRate =
                windowHours == 0 ? 0.0 : defectsCount / windowHours;

        // ✅ Round avgDefectRate to 2 decimals
        avgDefectRate = Math.round(avgDefectRate * 100.0) / 100.0;

        String status =
                avgDefectRate < 2.0 ? "Healthy" : "Warning";

        return new StatsResult(
                machineId,
                start,
                end,
                eventsCount,
                defectsCount,
                avgDefectRate,
                status
        );
    }

    public record StatsResult(
            String machineId,
            Instant start,
            Instant end,
            long eventsCount,
            long defectsCount,
            double avgDefectRate,
            String status
    ) {
    }

    public List<TopDefectLineResult> getTopDefectLines(
            Instant start,
            Instant end,
            int limit
    ) {

        Pageable pageable = PageRequest.of(0, limit);

        List<Object[]> rows =
                eventRepository.findTopDefectLines(start, end, pageable);

        return rows.stream()
                .map(row -> {
                    String lineId = (String) row[0];
                    long totalDefects = (long) row[1];
                    long eventCount = (long) row[2];

                    double defectsPercent =
                            eventCount == 0
                                    ? 0.0
                                    : Math.round(
                                    (totalDefects * 100.0 / eventCount) * 100.0
                            ) / 100.0;

                    return new TopDefectLineResult(
                            lineId,
                            totalDefects,
                            eventCount,
                            defectsPercent
                    );
                })
                .toList();
    }
}