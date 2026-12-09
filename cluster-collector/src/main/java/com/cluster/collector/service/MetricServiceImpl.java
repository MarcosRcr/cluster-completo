package com.cluster.collector.service;

import com.cluster.collector.model.dto.MetricIngestDTO;
import com.cluster.collector.model.dto.MetricResponseDTO;
import com.cluster.collector.model.dto.MetricSummaryDTO;
import com.cluster.collector.model.dto.MetricMapper;
import com.cluster.collector.model.entity.NodeMetric;
import com.cluster.collector.repository.NodeMetricRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MetricServiceImpl implements MetricService {

    private final NodeMetricRepository repository;

    public MetricServiceImpl(NodeMetricRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public MetricResponseDTO saveMetric(MetricIngestDTO ingestDto) {
        NodeMetric entity = MetricMapper.toEntity(ingestDto);
        NodeMetric saved = repository.save(entity);
        return MetricMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MetricResponseDTO getLatestMetrics() {
        NodeMetric latest = repository.findTopByOrderByTimestampDesc();
        return MetricMapper.toResponseDTO(latest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetricResponseDTO> getMetricsHistory() {
        List<NodeMetric> history = repository.findTop60ByOrderByTimestampDesc();
        java.util.Collections.reverse(history);
        return MetricMapper.toResponseDTOList(history);
    }

    @Override
    @Transactional(readOnly = true)
    public MetricSummaryDTO getMetricsSummary() {
        NodeMetric latest = repository.findTopByOrderByTimestampDesc();
        List<NodeMetric> history = repository.findTop60ByOrderByTimestampDesc();
        java.util.Collections.reverse(history);
        return MetricMapper.toSummaryDTO(latest, history);
    }
}
