package com.factory.eventbackend.controller;

import com.factory.eventbackend.dto.TopDefectLineResult;
import com.factory.eventbackend.service.StatsService;
import com.factory.eventbackend.service.StatsService.StatsResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public StatsResult getStats(
            @RequestParam String machineId,
            @RequestParam Instant start,
            @RequestParam Instant end
    ) {
        return statsService.calculateStats(machineId, start, end);
    }

    @GetMapping("/stats/top-defect-lines")
    public List<TopDefectLineResult> getTopDefectLines(
            @RequestParam String factoryId,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit
    ) {

        return statsService.getTopDefectLines(from, to, limit);
    }
}
