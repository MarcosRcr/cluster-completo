package com.cluster.agent.mvc.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Lee la memoria RAM desde /proc/meminfo (MemTotal y MemAvailable).
 */
public class RamReader {

    private static final Path MEMINFO_PATH = Path.of("/proc/meminfo");

    /**
     * Devuelve un array de dos posiciones: {ramUsedMb, ramTotalMb}.
     * Si faltan datos, se usan ceros para esos campos y el ciclo continúa.
     */
    public long[] readRamMb() {
        try {
            long totalKb = 0;
            long availKb = 0;
            for (String line : Files.readAllLines(MEMINFO_PATH)) {
                if (line.startsWith("MemTotal:")) {
                    totalKb = parseKb(line);
                } else if (line.startsWith("MemAvailable:")) {
                    availKb = parseKb(line);
                }
            }
            long usedKb = Math.max(0, totalKb - availKb);
            return new long[]{usedKb / 1024, totalKb / 1024};
        } catch (Exception e) {
            System.err.println("[RamReader] Error leyendo /proc/meminfo: " + e.getMessage());
            return new long[]{0, 0};
        }
    }

    private long parseKb(String line) {
        String digits = line.replaceAll("\\D+", "");
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }
}
