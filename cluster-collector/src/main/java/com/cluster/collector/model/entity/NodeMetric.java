package com.cluster.collector.model.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "node_metrics")
public class NodeMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nodeId;

    @Column(nullable = false)
    private Instant timestamp;

    private double cpuUsagePercent;
    private long ramUsedMb;
    private long ramTotalMb;
    private double temperatureCelsius;
    private double powerWatts;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public double getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    public void setCpuUsagePercent(double cpuUsagePercent) {
        this.cpuUsagePercent = cpuUsagePercent;
    }

    public long getRamUsedMb() {
        return ramUsedMb;
    }

    public void setRamUsedMb(long ramUsedMb) {
        this.ramUsedMb = ramUsedMb;
    }

    public long getRamTotalMb() {
        return ramTotalMb;
    }

    public void setRamTotalMb(long ramTotalMb) {
        this.ramTotalMb = ramTotalMb;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public double getPowerWatts() {
        return powerWatts;
    }

    public void setPowerWatts(double powerWatts) {
        this.powerWatts = powerWatts;
    }
}
