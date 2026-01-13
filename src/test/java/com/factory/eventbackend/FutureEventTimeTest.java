package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.repository.EventRepository;
import com.factory.eventbackend.service.EventIngestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FutureEventTimeTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void cleanDatabase() {
        eventRepository.deleteAll();
    }

    @Test
    void eventWithFutureEventTime_shouldBeRejected() {

        EventRequest request = new EventRequest();
        request.setEventId("EVT-FUTURE");
        request.setEventTime(Instant.now().plus(1, ChronoUnit.DAYS));
        request.setMachineId("M-1");
        request.setDurationMs(1000L);
        request.setDefectCount(1);

        ingestionService.ingestBatch(List.of(request));

        assertThat(eventRepository.count()).isEqualTo(0);
    }
}
