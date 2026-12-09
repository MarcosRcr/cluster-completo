package com.cluster.collector.service;

import com.cluster.collector.model.dto.MetricIngestDTO;
import com.cluster.collector.model.dto.MetricResponseDTO;
import com.cluster.collector.model.dto.MetricSummaryDTO;
import java.util.List;

public interface MetricService {

    MetricResponseDTO saveMetric(MetricIngestDTO ingestDto);

    MetricResponseDTO getLatestMetrics();

    List<MetricResponseDTO> getMetricsHistory();

    MetricSummaryDTO getMetricsSummary();
}
