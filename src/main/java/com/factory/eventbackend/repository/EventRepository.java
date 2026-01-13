package com.factory.eventbackend.repository;

import com.factory.eventbackend.domain.EventEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<EventEntity, Long> {

    Optional<EventEntity> findByEventId(String eventId);

    // ✅ NEW: Fetch all existing events for batch ingest in ONE query
    List<EventEntity> findAllByEventIdIn(List<String> eventIds);

    List<EventEntity> findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
            String machineId,
            Instant start,
            Instant end
    );

    @Query("""
        SELECT e.machineId,
               SUM(e.defectCount),
               COUNT(e)
        FROM EventEntity e
        WHERE e.eventTime >= :start
          AND e.eventTime < :end
          AND e.defectCount >= 0
        GROUP BY e.machineId
        ORDER BY SUM(e.defectCount) DESC
    """)
    List<Object[]> findTopDefectLines(
            @Param("start") Instant start,
            @Param("end") Instant end,
            Pageable pageable
    );
}
