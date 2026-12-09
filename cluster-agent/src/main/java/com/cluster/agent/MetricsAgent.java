package com.cluster.agent;

import com.cluster.agent.mvc.controller.MetricsController;
import com.cluster.agent.mvc.controller.MetricsScheduler;
import com.cluster.agent.mvc.model.CpuReader;
import com.cluster.agent.mvc.model.PowerEstimator;
import com.cluster.agent.mvc.model.RamReader;
import com.cluster.agent.mvc.model.ThermalReader;
import com.cluster.agent.mvc.view.MetricsPayloadBuilder;
import com.cluster.agent.mvc.view.MqttPublisher;

/**
 * Punto de entrada del agente de métricas.
 *
 * Su única responsabilidad es leer la configuración del entorno, construir el
 * grafo de dependencias del MVC y arrancar el scheduler. Toda la lógica de
 * negocio reside en las capas model/view/controller.
 */
public class MetricsAgent {

    public static void main(String[] args) {
        // Configuración desde variables de entorno (con valores por defecto)
        String brokerUrl = System.getenv().getOrDefault("MQTT_BROKER", "tcp://nodo-maestro:1883");
        String topic = System.getenv().getOrDefault("MQTT_TOPIC", "cluster/nodes/orangepi/metrics");
        String nodeId = System.getenv().getOrDefault("NODE_ID", "orangepi-5-pro");
        long intervalSeconds = Long.parseLong(
                System.getenv().getOrDefault("INTERVAL_SEC", "2")
        );
        int qos = 1;

        // Construcción del grafo de dependencias (inyección manual)
        CpuReader cpuReader = new CpuReader();
        RamReader ramReader = new RamReader();
        ThermalReader thermalReader = new ThermalReader();
        PowerEstimator powerEstimator = new PowerEstimator();

        MetricsPayloadBuilder payloadBuilder = new MetricsPayloadBuilder();
        MqttPublisher mqttPublisher = new MqttPublisher(brokerUrl, nodeId + "-agent", topic, qos);

        MetricsController controller = new MetricsController(
                cpuReader,
                ramReader,
                thermalReader,
                powerEstimator,
                payloadBuilder,
                mqttPublisher,
                nodeId,
                topic
        );

        MetricsScheduler scheduler = new MetricsScheduler(controller, intervalSeconds);

        // Shutdown hook: cerrar MQTT y detener el scheduler limpiamente
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("[MetricsAgent] Apagando agente...");
            scheduler.stop();
            mqttPublisher.close();
        }));

        // Conectar MQTT y arrancar el scheduler
        mqttPublisher.connect();
        scheduler.start();

        System.out.println("[MetricsAgent] Agente iniciado. Nodo: " + nodeId + ", Broker: " + brokerUrl);
    }
}
