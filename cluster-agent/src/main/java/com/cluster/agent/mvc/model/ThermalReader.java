package com.cluster.agent.mvc.model;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lee la temperatura desde /sys/class/thermal/thermal_zone0/temp
 * (valor en milígrados Celsius, se convierte a grados Celsius).
 */
public class ThermalReader {

    private static final Path THERMAL_PATH = Path.of("/sys/class/thermal/thermal_zone0/temp");

    /**
     * Devuelve la temperatura en grados Celsius.
     * Devuelve 0.0 si el archivo no existe o no se puede leer/parsear.
     */
    public double readTemperatureCelsius() {
        try {
            if (Files.exists(THERMAL_PATH)) {
                String raw = Files.readString(THERMAL_PATH).trim();
                return Double.parseDouble(raw) / 1000.0;
            }
        } catch (Exception ignored) {
        }
        return 0.0;
    }
}
