package com.factory.eventbackend;

import com.factory.eventbackend.dto.EventRequest;

import java.time.Instant;

public class EventRequestBuilder {

    private final EventRequest request = new EventRequest();

    public EventRequestBuilder eventId(String eventId) {
        setField("eventId", eventId);
        return this;
    }

    public EventRequestBuilder machineId(String machineId) {
        setField("machineId", machineId);
        return this;
    }

    public EventRequestBuilder eventTime(Instant eventTime) {
        setField("eventTime", eventTime);
        return this;
    }

    public EventRequestBuilder durationMs(Long durationMs) {
        setField("durationMs", durationMs);
        return this;
    }

    public EventRequestBuilder defectCount(Integer defectCount) {
        setField("defectCount", defectCount);
        return this;
    }

    public EventRequest build() {
        return request;
    }

    private void setField(String fieldName, Object value) {
        try {
            var field = EventRequest.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(request, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
