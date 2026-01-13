package com.factory.eventbackend.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "events",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "eventId")
        }
)
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String eventId;

    @Column(nullable = false)
    private Instant eventTime;

    @Column(nullable = false)
    private Instant receivedTime;

    @Column(nullable = false)
    private String machineId;

    @Column(nullable = false)
    private long durationMs;

    @Column(nullable = false)
    private int defectCount;

    @Column(nullable = false)
    private String payloadHash;

    protected EventEntity() {
        // Required by JPA
    }

    public EventEntity(
            String eventId,
            Instant eventTime,
            Instant receivedTime,
            String machineId,
            long durationMs,
            int defectCount,
            String payloadHash
    ) {
        this.eventId = eventId;
        this.eventTime = eventTime;
        this.receivedTime = receivedTime;
        this.machineId = machineId;
        this.durationMs = durationMs;
        this.defectCount = defectCount;
        this.payloadHash = payloadHash;
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public Instant getReceivedTime() {
        return receivedTime;
    }

    public String getMachineId() {
        return machineId;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public int getDefectCount() {
        return defectCount;
    }

    public String getPayloadHash() {
        return payloadHash;
    }

    public void updateFrom(EventEntity newer) {
        this.eventTime = newer.eventTime;
        this.receivedTime = newer.receivedTime;
        this.machineId = newer.machineId;
        this.durationMs = newer.durationMs;
        this.defectCount = newer.defectCount;
        this.payloadHash = newer.payloadHash;
    }
}
