package com.factory.eventbackend.dto;

import java.time.Instant;

public class StatsResult {

    private final String machineId;
    private final Instant start;
    private final Instant end;
    private final long eventsCount;
    private final long defectsCount;
    private final double avgDefectRate;
    private final String status;

    public StatsResult(
            String machineId,
            Instant start,
            Instant end,
            long eventsCount,
            long defectsCount,
            double avgDefectRate,
            String status
    ) {
        this.machineId = machineId;
        this.start = start;
        this.end = end;
        this.eventsCount = eventsCount;
        this.defectsCount = defectsCount;
        this.avgDefectRate = avgDefectRate;
        this.status = status;
    }

    public String getMachineId() {
        return machineId;
    }

    public Instant getStart() {
        return start;
    }

    public Instant getEnd() {
        return end;
    }

    public long getEventsCount() {
        return eventsCount;
    }

    public long getDefectsCount() {
        return defectsCount;
    }

    public double getAvgDefectRate() {
        return avgDefectRate;
    }

    public String getStatus() {
        return status;
    }
}
