package com.cluster.agent.mvc.controller;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Ejecuta el MetricsController periódicamente usando un
 * ScheduledExecutorService de un solo hilo.
 *
 * El task se envuelve en try/catch (Throwable) para garantizar que
 * ningún error en un ciclo detenga el programador.
 */
public class MetricsScheduler {

    private final MetricsController controller;
    private final long intervalSeconds;
    private final ScheduledExecutorService scheduler;

    private boolean running = false;

    public MetricsScheduler(MetricsController controller, long intervalSeconds) {
        this.controller = controller;
        this.intervalSeconds = intervalSeconds;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "metrics-scheduler");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Inicia el ciclo periódico de recolección y publicación.
     */
    public void start() {
        if (running) {
            return;
        }
        running = true;
        scheduler.scheduleAtFixedRate(this::runCycle, 0, intervalSeconds, TimeUnit.SECONDS);
        System.out.println("[MetricsScheduler] Scheduler iniciado. Intervalo: " + intervalSeconds + "s");
    }

    /**
     * Detiene el scheduler (no espera a ciclos en curso).
     */
    public void stop() {
        running = false;
        scheduler.shutdownNow();
        System.out.println("[MetricsScheduler] Scheduler detenido.");
    }

    private void runCycle() {
        try {
            controller.collectAndPublishOnce();
        } catch (Throwable t) {
            // Captura incluso Error para que el ScheduledExecutorService no se detenga
            System.err.println("[MetricsScheduler] Error inesperado en ciclo: " + t.getMessage());
        }
    }
}
