# Cluster Completo

Proyecto de monitoreo de clúster compuesto por dos módulos Java/Maven:

- **cluster-agent** — Agente que corre en Orange Pi, lee métricas (CPU, RAM, temperatura, energía) y las publica por MQTT.
- **cluster-collector** — Servidor Spring Boot que se suscribe al broker MQTT, guarda las métricas en MariaDB y las expone mediante una API REST con dashboard web.

## Estructura

```
cluster-completo/
├── cluster-agent/           # Agente de métricas (Orange Pi)
│   └── src/main/java/com/cluster/agent/
├── cluster-collector/       # Collectora Spring Boot + dashboard
│   └── src/main/java/com/cluster/collector/
└── application.properties.example  # Configuración de ejemplo
```

## Requisitos

- Java 21+
- Maven 3.x
- MariaDB
- Broker MQTT (ej. Mosquitto)

## Configuración

Copia el archivo de ejemplo y rellena tus valores reales:

```bash
cp application.properties.example cluster-collector/src/main/resources/application.properties
```

**Importante:** `application.properties` contiene credenciales y está ignorado en Git (`.gitignore`) para no subir secretos al repositorio.

## Ejecutar

Agente:
```bash
cd cluster-agent
mvn package
java -target/orangepi-metrics-agent-1.0.0.jar
```

Collectora:
```bash
cd cluster-collector
mvn spring-boot:run
```

El dashboard queda disponible en `http://localhost:8091`.

## Licencia

Uso educativo. Puedes estudiarlo y modificarlo libremente.
