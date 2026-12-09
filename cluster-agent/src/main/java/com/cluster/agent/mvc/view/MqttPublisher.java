package com.cluster.agent.mvc.view;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Publica mensajes por MQTT usando Eclipse Paho. Gestiona la conexión,
 * la reconexión automática y el cierre limpio del cliente.
 */
public class MqttPublisher {

    private final String brokerUrl;
    private final String clientId;
    private final String topic;
    private final int qos;

    private MqttClient mqttClient;

    public MqttPublisher(String brokerUrl, String clientId, String topic, int qos) {
        this.brokerUrl = brokerUrl;
        this.clientId = clientId;
        this.topic = topic;
        this.qos = qos;
    }

    /**
     * Establece la conexión con el broker MQTT (con reconexión automática).
     * Si ya está conectado, no hace nada.
     */
    public synchronized void connect() {
        try {
            if (mqttClient == null) {
                mqttClient = new MqttClient(brokerUrl, clientId, new MemoryPersistence());
            }
            if (!mqttClient.isConnected()) {
                MqttConnectOptions options = new MqttConnectOptions();
                options.setAutomaticReconnect(true);
                options.setCleanSession(true);
                options.setConnectionTimeout(5);
                mqttClient.connect(options);
                System.out.println("[MqttPublisher] Conectado a MQTT: " + brokerUrl);
            }
        } catch (MqttException e) {
            System.err.println("[MqttPublisher] Error conectando a MQTT (" + brokerUrl + "): " + e.getMessage());
        }
    }

    /**
     * Publica un payload en el topic configurado.
     * Devuelve true si se publicó correctamente, false en caso contrario.
     * Nunca lanza excepciones al llamador.
     */
    public synchronized boolean publish(String payload) {
        try {
            if (mqttClient == null || !mqttClient.isConnected()) {
                connect();
            }
            if (mqttClient != null && mqttClient.isConnected()) {
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(qos);
                mqttClient.publish(topic, message);
                return true;
            }
        } catch (MqttException e) {
            System.err.println("[MqttPublisher] Error publicando en MQTT: " + e.getMessage());
            // Forzar reconexión en el próximo ciclo
            try {
                if (mqttClient != null) {
                    mqttClient.close();
                }
            } catch (MqttException ignored) {
            }
            mqttClient = null;
        }
        return false;
    }

    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }

    /**
     * Cierra la conexión MQTT limpiamente (llamado en shutdown).
     */
    public synchronized void close() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
                System.out.println("[MqttPublisher] Desconectado de MQTT.");
            }
        } catch (MqttException e) {
            System.err.println("[MqttPublisher] Error cerrando conexión MQTT: " + e.getMessage());
        } finally {
            mqttClient = null;
        }
    }
}
