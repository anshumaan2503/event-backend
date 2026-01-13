package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.dto.TopDefectLineResult;
import com.factory.eventbackend.repository.EventRepository;
import com.factory.eventbackend.service.EventIngestionService;
import com.factory.eventbackend.service.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TopDefectLinesTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private StatsService statsService;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void cleanDatabase() {
        eventRepository.deleteAll();
    }

    @Test
    void shouldReturnTopDefectLinesOrderedByDefects() {

        Instant now = Instant.now();

        EventRequest line1 = new EventRequest();
        line1.setEventId("E-1");
        line1.setEventTime(now);
        line1.setMachineId("LINE-1");
        line1.setDurationMs(1000L);
        line1.setDefectCount(5);

        EventRequest line2 = new EventRequest();
        line2.setEventId("E-2");
        line2.setEventTime(now);
        line2.setMachineId("LINE-2");
        line2.setDurationMs(1000L);
        line2.setDefectCount(2);

        EventRequest ignored = new EventRequest();
        ignored.setEventId("E-3");
        ignored.setEventTime(now);
        ignored.setMachineId("LINE-1");
        ignored.setDurationMs(1000L);
        ignored.setDefectCount(-1);

        ingestionService.ingestBatch(List.of(line1, line2, ignored));

        List<TopDefectLineResult> results =
                statsService.getTopDefectLines(
                        now.minusSeconds(60),
                        now.plusSeconds(60),
                        10
                );

        assertThat(results).hasSize(2);
        assertThat(results.get(0).lineId()).isEqualTo("LINE-1");
        assertThat(results.get(0).totalDefects()).isEqualTo(5);
        assertThat(results.get(1).lineId()).isEqualTo("LINE-2");
        assertThat(results.get(1).totalDefects()).isEqualTo(2);
    }
}
