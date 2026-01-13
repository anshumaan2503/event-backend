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
class UpdateVsOlderEventTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void cleanDatabase() {
        eventRepository.deleteAll();
    }

    @Test
    void olderEventShouldNotOverrideNewerOne() {

        EventRequest first = new EventRequest();
        first.setEventId("EVT-1");
        first.setEventTime(Instant.now());
        first.setMachineId("M-1");
        first.setDurationMs(1000L);
        first.setDefectCount(1);

        EventRequest second = new EventRequest();
        second.setEventId("EVT-1");
        second.setEventTime(Instant.now().minusSeconds(3600)); // older eventTime
        second.setMachineId("M-1");
        second.setDurationMs(1000L);
        second.setDefectCount(2);

        var response =
                ingestionService.ingestBatch(List.of(first, second));

        assertThat(response.getUpdated()).isEqualTo(1);
        assertThat(response.getDeduped()).isEqualTo(0);
    }
}
