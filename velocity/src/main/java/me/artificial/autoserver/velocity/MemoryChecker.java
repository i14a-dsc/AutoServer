package me.artificial.autoserver.velocity;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.OptionalLong;

public final class MemoryChecker {
    private static final long BYTES_PER_MB = 1024L * 1024L;

    private MemoryChecker() {
    }

    public static OptionalLong getAvailableMemoryMb() {
        OptionalLong fromProc = readMemAvailableMb(Path.of("/proc/meminfo"));
        if (fromProc.isPresent()) {
            return fromProc;
        }
        try {
            java.lang.management.OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
            if (os instanceof com.sun.management.OperatingSystemMXBean sunOs) {
                long free = sunOs.getFreeMemorySize();
                if (free >= 0) {
                    return OptionalLong.of(free / BYTES_PER_MB);
                }
            }
        } catch (Throwable ignored) {
        }
        return OptionalLong.empty();
    }

    static OptionalLong readMemAvailableMb(Path meminfo) {
        try {
            if (!Files.isReadable(meminfo)) {
                return OptionalLong.empty();
            }
            List<String> lines = Files.readAllLines(meminfo);
            for (String line : lines) {
                if (line.startsWith("MemAvailable:")) {
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length >= 2) {
                        long kb = Long.parseLong(parts[1]);
                        return OptionalLong.of(kb / 1024L);
                    }
                }
            }
        } catch (IOException | NumberFormatException ignored) {
        }
        return OptionalLong.empty();
    }
}
