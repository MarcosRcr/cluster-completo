package com.cluster.agent.mvc.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Lee el uso de CPU desde /proc/stat y conserva el estado previo de ticks
 * necesario para calcular el porcentaje de uso por delta entre ciclos.
 */
public class CpuReader {

    private static final Path STAT_PATH = Path.of("/proc/stat");

    private long[] previousTicks = null;

    /**
     * Lee /proc/stat, calcula el % de uso de CPU desde la última lectura y
     * actualiza el estado interno de ticks previos.
     *
     * @return porcentaje de uso de CPU entre 0.0 y 100.0. Devuelve 0.0 en la
     *         primera llamada (no hay delta previo) o si falla la lectura.
     */
    public double readCpuUsagePercent() {
        try {
            long[] current = readCpuTicks();
            if (previousTicks == null) {
                previousTicks = current;
                return 0.0;
            }

            long prevIdle = previousTicks[3] + previousTicks[4];
            long currIdle = current[3] + current[4];

            long prevTotal = 0;
            long currTotal = 0;
            for (long v : previousTicks) prevTotal += v;
            for (long v : current) currTotal += v;

            previousTicks = current;

            long totalDelta = currTotal - prevTotal;
            long idleDelta = currIdle - prevIdle;
            if (totalDelta <= 0) return 0.0;

            double usage = ((double) (totalDelta - idleDelta) / (double) totalDelta) * 100.0;
            return Math.max(0.0, Math.min(100.0, usage));
        } catch (Exception e) {
            System.err.println("[CpuReader] Error leyendo /proc/stat: " + e.getMessage());
            return 0.0;
        }
    }

    private long[] readCpuTicks() throws IOException {
        List<String> lines = Files.readAllLines(STAT_PATH);
        for (String line : lines) {
            if (line.startsWith("cpu ")) {
                String[] parts = line.trim().split("\\s+");
                long[] ticks = new long[Math.min(parts.length - 1, 8)];
                for (int i = 0; i < ticks.length; i++) {
                    ticks[i] = Long.parseLong(parts[i + 1]);
                }
                return ticks;
            }
        }
        throw new IOException("No se encontró la línea 'cpu' en /proc/stat");
    }
}
