package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.repository.EventRepository;
import com.factory.eventbackend.service.EventIngestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InvalidDurationTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void cleanDatabase() {
        eventRepository.deleteAll();
    }

    @Test
    void eventWithInvalidDuration_shouldBeRejected() {

        EventRequest request = new EventRequest();
        request.setEventId("EVT-INVALID-DURATION");
        request.setEventTime(Instant.now());
        request.setMachineId("M-1");
        request.setDurationMs(-10L);
        request.setDefectCount(1);

        ingestionService.ingestBatch(List.of(request));

        assertThat(eventRepository.count()).isEqualTo(0);
    }
}
