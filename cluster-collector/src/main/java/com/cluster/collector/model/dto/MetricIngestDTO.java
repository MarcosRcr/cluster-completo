package com.cluster.collector.model.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record MetricIngestDTO(
    @NotBlank(message = "nodeId es obligatorio")
    String nodeId,

    Instant timestamp,

    @Min(value = 0, message = "cpuUsagePercent no puede ser negativo")
    @Max(value = 100, message = "cpuUsagePercent no puede exceder 100")
    double cpuUsagePercent,

    @Min(value = 0, message = "ramUsedMb no puede ser negativo")
    long ramUsedMb,

    @Min(value = 0, message = "ramTotalMb no puede ser negativo")
    long ramTotalMb,

    @Min(value = -273, message = "temperatureCelsius no puede ser menor al cero absoluto")
    double temperatureCelsius,

    @Min(value = 0, message = "powerWatts no puede ser negativo")
    double powerWatts
) {
}
