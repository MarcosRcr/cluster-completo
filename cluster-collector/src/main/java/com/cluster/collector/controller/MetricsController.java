package com.cluster.collector.controller;

import com.cluster.collector.model.dto.MetricResponseDTO;
import com.cluster.collector.model.dto.MetricSummaryDTO;
import com.cluster.collector.service.MetricService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final MetricService metricService;

    public MetricsController(MetricService metricService) {
        this.metricService = metricService;
    }

    @GetMapping("/latest")
    public ResponseEntity<MetricResponseDTO> getLatest() {
        MetricResponseDTO latest = metricService.getLatestMetrics();
        return ResponseEntity.ok(latest);
    }

    @GetMapping("/history")
    public ResponseEntity<List<MetricResponseDTO>> getHistory() {
        List<MetricResponseDTO> history = metricService.getMetricsHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/summary")
    public ResponseEntity<MetricSummaryDTO> getSummary() {
        MetricSummaryDTO summary = metricService.getMetricsSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/favicon.ico")
    public ResponseEntity<Void> favicon() {
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
