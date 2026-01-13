package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.repository.EventRepository;
import com.factory.eventbackend.service.EventIngestionService;
import com.factory.eventbackend.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class StatsIgnoreNegativeDefectCountTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private StatsService statsService;

    @Autowired
    private EventRepository eventRepository;

    @Test
    void eventsWithNegativeDefectCount_shouldBeIgnoredInStats() {

        Instant now = Instant.now();

        EventRequest valid = new EventRequest();
        valid.setEventId("EVT-VALID");
        valid.setEventTime(now);
        valid.setMachineId("M-1");
        valid.setDurationMs(1000L);
        valid.setDefectCount(2);

        EventRequest ignored = new EventRequest();
        ignored.setEventId("EVT-IGNORED");
        ignored.setEventTime(now);
        ignored.setMachineId("M-1");
        ignored.setDurationMs(1000L);
        ignored.setDefectCount(-1);

        ingestionService.ingestBatch(List.of(valid, ignored));

        StatsService.StatsResult result =
                statsService.calculateStats(
                        "M-1",
                        now.minusSeconds(60),
                        now.plusSeconds(60)
                );

        assertThat(eventRepository.count()).isEqualTo(2);
        assertThat(result.defectsCount()).isEqualTo(2);

    }
}
