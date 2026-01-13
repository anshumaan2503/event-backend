package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DeduplicationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void identicalEventIdAndPayloadShouldBeDeduped() {

        EventRequest event = new EventRequestBuilder()
                .eventId("E-1")
                .machineId("M-1")
                .eventTime(Instant.now())
                .durationMs(1000L)
                .defectCount(0)
                .build();

        List<EventRequest> batch = List.of(event, event);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        "/events/batch",
                        HttpMethod.POST,
                        new HttpEntity<>(batch),
                        String.class
                );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("\"accepted\":1");
        assertThat(response.getBody()).contains("\"deduped\":1");
    }
}
