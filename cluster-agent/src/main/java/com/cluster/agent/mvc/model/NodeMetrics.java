package com.cluster.agent.mvc.model;

import java.time.Instant;

/**
 * DTO inmutable con las métricas de un nodo del cluster.
 * Representa el modelo de datos que fluye entre Controller y View.
 */
public record NodeMetrics(
        String nodeId,
        Instant timestamp,
        double cpuUsagePercent,
        long ramUsedMb,
        long ramTotalMb,
        double temperatureCelsius,
        double powerWatts
) {
}
