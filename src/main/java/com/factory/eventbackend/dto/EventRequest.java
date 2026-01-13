package com.factory.eventbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class EventRequest {

    @NotBlank
    private String eventId;

    @NotNull
    private Instant eventTime;

    private Instant receivedTime;

    @NotBlank
    private String machineId;

    @NotNull
    private Long durationMs;

    @NotNull
    private Integer defectCount;

    // ✅ ADD SETTERS
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public void setReceivedTime(Instant receivedTime) {
        this.receivedTime = receivedTime;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public void setDefectCount(Integer defectCount) {
        this.defectCount = defectCount;
    }

    // existing getters stay unchanged
    public String getEventId() { return eventId; }
    public Instant getEventTime() { return eventTime; }
    public Instant getReceivedTime() { return receivedTime; }
    public String getMachineId() { return machineId; }
    public Long getDurationMs() { return durationMs; }
    public Integer getDefectCount() { return defectCount; }
}
