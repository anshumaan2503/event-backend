package com.factory.eventbackend.controller;

import com.factory.eventbackend.dto.BatchIngestResponse;
import com.factory.eventbackend.dto.EventRequest;
import com.factory.eventbackend.service.EventIngestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventIngestionController {

    private final EventIngestionService ingestionService;

    public EventIngestionController(EventIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/batch")
    public BatchIngestResponse ingestBatch(
            @RequestBody @Valid List<EventRequest> requests
    ) {
        return ingestionService.ingestBatch(requests);
    }
}
