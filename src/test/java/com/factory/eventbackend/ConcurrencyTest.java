package com.factory.eventbackend;

import com.factory.eventbackend.service.EventIngestionService;
import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrencyTest {

    @Autowired
    private EventIngestionService ingestionService;

    @Autowired
    private EventRepository eventRepository;

    @Test
    void concurrentIngestion_sameEvent_shouldCreateSingleRecord() throws InterruptedException {

        int threadCount = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        EventRequest request = new EventRequest();
        request.setEventId("EVT-CONCURRENT-1");
        request.setEventTime(Instant.now());
        request.setMachineId("MACHINE-1");
        request.setDurationMs(1000L);
        request.setDefectCount(1);
        // DO NOT set receivedTime — backend controls it

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    startLatch.await(); // force true parallel start
                    ingestionService.ingestBatch(List.of(request));
                } catch (Exception ignored) {
                    // concurrency issues surface via DB assertion
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        assertThat(eventRepository.count()).isEqualTo(1);
    }
}
