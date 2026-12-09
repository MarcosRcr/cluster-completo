package com.cluster.collector.mqtt;

import com.cluster.collector.model.dto.MetricIngestDTO;
import com.cluster.collector.service.MetricService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class MqttMetricsSubscriber {

    private static final Logger log = LoggerFactory.getLogger(MqttMetricsSubscriber.class);

    private final MetricService metricService;
    private final ObjectMapper objectMapper;

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.client.id}")
    private String clientId;

    @Value("${mqtt.topic}")
    private String topic;

    private MqttClient client;

    public MqttMetricsSubscriber(MetricService metricService, ObjectMapper objectMapper) {
        this.metricService = metricService;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void start() {
        try {
            client = new MqttClient(brokerUrl, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.error("Conexión MQTT perdida: {}", cause != null ? cause.getMessage() : "desconocido");
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    try {
                        String json = new String(message.getPayload(), StandardCharsets.UTF_8);
                        MetricIngestDTO dto = objectMapper.readValue(json, MetricIngestDTO.class);
                        metricService.saveMetric(dto);
                        log.info(
                            "Guardado MQTT -> nodo: {} | Temp: {:.2f}°C | CPU: {:.2f}%% | RAM: {}/{} MB | {:.2f} W",
                            dto.nodeId(),
                            dto.temperatureCelsius(),
                            dto.cpuUsagePercent(),
                            dto.ramUsedMb(),
                            dto.ramTotalMb(),
                            dto.powerWatts()
                        );
                    } catch (JsonProcessingException e) {
                        log.error("Error parseando JSON MQTT (mensaje ignorado): {}", e.getMessage());
                    } catch (Exception e) {
                        log.error("Error procesando métrica MQTT (mensaje ignorado): {}", e.getMessage());
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // No se requiere acción
                }
            });

            client.connect(options);
            client.subscribe(topic, 1);
            log.info("Suscrito a MQTT: {} en {}", topic, brokerUrl);
        } catch (MqttException e) {
            log.error("Error iniciando suscriptor MQTT: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void stop() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                client.close();
            }
        } catch (MqttException ignored) {
            log.warn("Error cerrando cliente MQTT", ignored);
        }
    }
}
