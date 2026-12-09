package com.cluster.collector.model.dto;

import java.util.List;

public record MetricSummaryDTO(
    MetricResponseDTO latest,
    List<MetricResponseDTO> history
) {
}
