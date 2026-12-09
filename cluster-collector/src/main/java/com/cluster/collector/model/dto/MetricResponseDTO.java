package com.cluster.collector.model.dto;

import java.time.Instant;

public record MetricResponseDTO(
    Long id,
    String nodeId,
    Instant timestamp,
    double cpuUsagePercent,
    long ramUsedMb,
    long ramTotalMb,
    double temperatureCelsius,
    double powerWatts
) {
}
