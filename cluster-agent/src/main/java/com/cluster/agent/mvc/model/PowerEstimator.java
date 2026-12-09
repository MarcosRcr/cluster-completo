package com.cluster.agent.mvc.model;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Estima el consumo de potencia en Watts a partir del % de CPU y la
 * frecuencia actual de la CPU.
 */
public class PowerEstimator {

    private static final Path FREQ_PATH = Path.of("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq");

    /**
     * Estima los Watts: (1.8 + cpuPercent/100 * 6.5) * freqFactor.
     * Si no se puede leer la frecuencia, se usa freqFactor = 1.0.
     */
    public double estimatePowerWatts(double cpuPercent) {
        double freqFactor = 1.0;
        try {
            if (Files.exists(FREQ_PATH)) {
                long khz = Long.parseLong(Files.readString(FREQ_PATH).trim());
                freqFactor = Math.max(0.4, Math.min(1.2, khz / 2400000.0));
            }
        } catch (Exception ignored) {
        }
        return (1.8 + (cpuPercent / 100.0) * 6.5) * freqFactor;
    }
}
