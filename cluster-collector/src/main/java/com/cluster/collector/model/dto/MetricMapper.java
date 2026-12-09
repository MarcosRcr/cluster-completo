package com.cluster.collector.model.dto;

import com.cluster.collector.model.entity.NodeMetric;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public final class MetricMapper {

    private MetricMapper() {
    }

    public static NodeMetric toEntity(MetricIngestDTO dto) {
        if (dto == null) {
            return null;
        }
        NodeMetric entity = new NodeMetric();
        entity.setNodeId(dto.nodeId());
        entity.setTimestamp(dto.timestamp() != null ? dto.timestamp() : Instant.now());
        entity.setCpuUsagePercent(dto.cpuUsagePercent());
        entity.setRamUsedMb(dto.ramUsedMb());
        entity.setRamTotalMb(dto.ramTotalMb());
        entity.setTemperatureCelsius(dto.temperatureCelsius());
        entity.setPowerWatts(dto.powerWatts());
        return entity;
    }

    public static MetricResponseDTO toResponseDTO(NodeMetric entity) {
        if (entity == null) {
            return null;
        }
        return new MetricResponseDTO(
            entity.getId(),
            entity.getNodeId(),
            entity.getTimestamp(),
            entity.getCpuUsagePercent(),
            entity.getRamUsedMb(),
            entity.getRamTotalMb(),
            entity.getTemperatureCelsius(),
            entity.getPowerWatts()
        );
    }

    public static List<MetricResponseDTO> toResponseDTOList(List<NodeMetric> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
            .map(MetricMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    public static MetricSummaryDTO toSummaryDTO(NodeMetric latest, List<NodeMetric> history) {
        return new MetricSummaryDTO(
            toResponseDTO(latest),
            toResponseDTOList(history)
        );
    }
}
