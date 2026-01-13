package com.factory.eventbackend.dto;

public record TopDefectLineResult(
        String lineId,
        long totalDefects,
        long eventCount,
        double defectsPercent
) {
}
