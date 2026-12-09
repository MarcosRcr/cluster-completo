package com.cluster.agent.mvc.controller;

import com.cluster.agent.mvc.model.CpuReader;
import com.cluster.agent.mvc.model.NodeMetrics;
import com.cluster.agent.mvc.model.PowerEstimator;
import com.cluster.agent.mvc.model.RamReader;
import com.cluster.agent.mvc.model.ThermalReader;
import com.cluster.agent.mvc.view.MetricsPayloadBuilder;
import com.cluster.agent.mvc.view.MqttPublisher;

import java.time.Instant;

/**
 * Orquesta un ciclo completo de recolección de métricas:
 * 1. Pide datos a los lectores del Modelo.
 * 2. Construye el DTO NodeMetrics.
 * 3. Pasa el DTO a la View para serializar a JSON y publicar por MQTT.
 *
 * Toda excepción es capturada internamente para que un ciclo fallido no
 * detenga el scheduler.
 */
public class MetricsController {

    private final CpuReader cpuReader;
    private final RamReader ramReader;
    private final ThermalReader thermalReader;
    private final PowerEstimator powerEstimator;
    private final MetricsPayloadBuilder payloadBuilder;
    private final MqttPublisher mqttPublisher;

    private final String nodeId;
    private final String topic;

    public MetricsController(
            CpuReader cpuReader,
            RamReader ramReader,
            ThermalReader thermalReader,
            PowerEstimator powerEstimator,
            MetricsPayloadBuilder payloadBuilder,
            MqttPublisher mqttPublisher,
            String nodeId,
            String topic
    ) {
        this.cpuReader = cpuReader;
        this.ramReader = ramReader;
        this.thermalReader = thermalReader;
        this.powerEstimator = powerEstimator;
        this.payloadBuilder = payloadBuilder;
        this.mqttPublisher = mqttPublisher;
        this.nodeId = nodeId;
        this.topic = topic;
    }

    /**
     * Ejecuta un ciclo de recolección y publicación.
     * Retorna true si el ciclo se completó sin errores críticos,
     * false si hubo algún fallo (leer, serializar o publicar).
     * Nunca lanza excepciones.
     */
    public boolean collectAndPublishOnce() {
        try {
            // 1. Leer métricas del Modelo
            double cpuPercent = cpuReader.readCpuUsagePercent();
            long[] ramMb = ramReader.readRamMb();
            double tempC = thermalReader.readTemperatureCelsius();
            double powerWatts = powerEstimator.estimatePowerWatts(cpuPercent);

            // 2. Construir DTO (timestamp se toma del DTO o se genera ahora)
            Instant now = Instant.now();
            NodeMetrics nodeMetrics = new NodeMetrics(
                    nodeId,
                    now,
                    cpuPercent,
                    ramMb[0],
                    ramMb[1],
                    tempC,
                    powerWatts
            );

            // 3. Serializar y publicar (View)
            String payload = payloadBuilder.build(nodeMetrics, nodeId, nodeMetrics.timestamp());
            boolean published = mqttPublisher.publish(payload);

            if (published) {
                System.out.println("Publicado -> " + payload);
            } else {
                System.err.println("[MetricsController] No se pudo publicar el payload por MQTT.");
            }

            return published;
        } catch (Exception e) {
            System.err.println("[MetricsController] Error en ciclo de métricas: " + e.getMessage());
            return false;
        }
    }
}
