package com.cluster.collector.repository;

import com.cluster.collector.model.entity.NodeMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NodeMetricRepository extends JpaRepository<NodeMetric, Long> {

    List<NodeMetric> findTop60ByOrderByTimestampDesc();

    NodeMetric findTopByOrderByTimestampDesc();
}
