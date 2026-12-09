package com.cluster.agent.mvc.view;

import com.cluster.agent.mvc.model.NodeMetrics;

import java.time.Instant;
import java.util.Locale;

/**
 * Construye el payload JSON de métricas a partir de un {@link NodeMetrics}.
 * No depende de librerías JSON externas para no modificar el pom.xml.
 */
public class MetricsPayloadBuilder {

    /**
     * Serializa el DTO a JSON con el esquema esperado por el receptor:
     * nodeId, timestamp (ISO-8601), cpuUsagePercent, ramUsedMb, ramTotalMb,
     * temperatureCelsius, powerWatts.
     *
     * @param nodeMetrics métricas del nodo (no null)
     * @param nodeId      identificador del nodo (sobrescribe el del DTO si difiere)
     * @param timestamp   timestamp de referencia; si es null se usa Instant.now()
     * @return cadena JSON lista para publicar por MQTT
     */
    public String build(NodeMetrics nodeMetrics, String nodeId, Instant timestamp) {
        Instant ts = (timestamp != null) ? timestamp : Instant.now();

        return String.format(
                Locale.US,
                "{\"nodeId\":\"%s\",\"timestamp\":\"%s\",\"cpuUsagePercent\":%.2f,\"ramUsedMb\":%d,\"ramTotalMb\":%d,\"temperatureCelsius\":%.2f,\"powerWatts\":%.2f}",
                escape(nodeId),
                ts.toString(),
                nodeMetrics.cpuUsagePercent(),
                nodeMetrics.ramUsedMb(),
                nodeMetrics.ramTotalMb(),
                nodeMetrics.temperatureCelsius(),
                nodeMetrics.powerWatts()
        );
    }

    /**
     * Escapa comillas dobles y backslashes en un string para evitar romper el JSON.
     */
    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
