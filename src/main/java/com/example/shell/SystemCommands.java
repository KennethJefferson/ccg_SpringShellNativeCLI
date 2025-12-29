package com.example.shell;

import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * System information commands demonstrating JVM introspection.
 *
 * These commands are particularly useful for comparing JRE vs GraalVM native
 * performance characteristics such as:
 * - Startup time
 * - Memory usage
 * - Runtime environment details
 */
@Component
@Command(group = "System Commands")
public class SystemCommands {

    private final Instant startTime = Instant.now();

    /**
     * Display system information.
     *
     * @return Formatted system information
     */
    @Command(command = "sysinfo", description = "Display system information")
    public String systemInfo() {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("           SYSTEM INFORMATION          \n");
        sb.append("═══════════════════════════════════════\n\n");

        // Java/GraalVM Info
        sb.append("☕ Java Runtime:\n");
        sb.append(String.format("   Version: %s\n", System.getProperty("java.version")));
        sb.append(String.format("   Vendor:  %s\n", System.getProperty("java.vendor")));
        sb.append(String.format("   VM Name: %s\n", runtime.getVmName()));
        sb.append(String.format("   VM Ver:  %s\n\n", runtime.getVmVersion()));

        // Memory Info
        long heapUsed = memory.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long heapMax = memory.getHeapMemoryUsage().getMax() / (1024 * 1024);
        long nonHeapUsed = memory.getNonHeapMemoryUsage().getUsed() / (1024 * 1024);

        sb.append("💾 Memory Usage:\n");
        sb.append(String.format("   Heap Used:     %d MB\n", heapUsed));
        sb.append(String.format("   Heap Max:      %d MB\n", heapMax));
        sb.append(String.format("   Non-Heap Used: %d MB\n\n", nonHeapUsed));

        // OS Info
        sb.append("🖥️  Operating System:\n");
        sb.append(String.format("   Name: %s\n", System.getProperty("os.name")));
        sb.append(String.format("   Arch: %s\n", System.getProperty("os.arch")));
        sb.append(String.format("   Ver:  %s\n\n", System.getProperty("os.version")));

        // Uptime
        Duration uptime = Duration.ofMillis(runtime.getUptime());
        sb.append("⏱️  Uptime:\n");
        sb.append(String.format("   %d hours, %d minutes, %d seconds\n",
                uptime.toHours(),
                uptime.toMinutesPart(),
                uptime.toSecondsPart()));

        sb.append("\n═══════════════════════════════════════");

        return sb.toString();
    }

    /**
     * Display memory usage statistics.
     *
     * @return Memory usage information
     */
    @Command(command = "memory", description = "Display memory usage statistics")
    public String memoryUsage() {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        Runtime runtime = Runtime.getRuntime();

        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory() / (1024 * 1024);

        StringBuilder sb = new StringBuilder();
        sb.append("💾 Memory Statistics:\n");
        sb.append(String.format("   Used:  %d MB\n", usedMemory));
        sb.append(String.format("   Free:  %d MB\n", freeMemory));
        sb.append(String.format("   Total: %d MB\n", totalMemory));
        sb.append(String.format("   Max:   %d MB\n", maxMemory));

        // Visual bar
        int percentage = (int) ((usedMemory * 100) / maxMemory);
        sb.append("\n   ");
        sb.append("│");
        for (int i = 0; i < 40; i++) {
            if (i < (percentage * 40 / 100)) {
                sb.append("█");
            } else {
                sb.append("░");
            }
        }
        sb.append("│ ").append(percentage).append("%");

        return sb.toString();
    }

    /**
     * Display environment variables.
     *
     * @param filter Optional filter pattern for variable names
     * @return Filtered environment variables
     */
    @Command(command = "env", description = "Display environment variables")
    public String environment(
            @Option(longNames = "filter", shortNames = 'f',
                    description = "Filter pattern (case-insensitive substring match)") String filter) {

        StringBuilder sb = new StringBuilder();
        sb.append("🔧 Environment Variables:\n\n");

        Map<String, String> env = System.getenv();
        env.entrySet().stream()
                .filter(e -> filter == null ||
                        e.getKey().toLowerCase().contains(filter.toLowerCase()))
                .sorted(Map.Entry.comparingByKey())
                .limit(20) // Limit output
                .forEach(e -> {
                    String value = e.getValue();
                    // Truncate long values
                    if (value.length() > 50) {
                        value = value.substring(0, 47) + "...";
                    }
                    sb.append(String.format("   %s=%s\n", e.getKey(), value));
                });

        if (filter != null) {
            sb.append("\n   (Filtered by: ").append(filter).append(")");
        } else {
            sb.append("\n   (Showing first 20 variables. Use --filter to search)");
        }

        return sb.toString();
    }

    /**
     * Display application uptime.
     *
     * @return Current uptime
     */
    @Command(command = "uptime", description = "Display application uptime")
    public String uptime() {
        Duration duration = Duration.between(startTime, Instant.now());

        return String.format("⏱️  Application has been running for: %d hours, %d minutes, %d seconds",
                duration.toHours(),
                duration.toMinutesPart(),
                duration.toSecondsPart());
    }

    /**
     * Request garbage collection.
     *
     * @return GC request confirmation
     */
    @Command(command = "gc", description = "Request garbage collection")
    public String requestGarbageCollection() {
        Runtime runtime = Runtime.getRuntime();

        long beforeFree = runtime.freeMemory() / (1024 * 1024);
        long beforeTotal = runtime.totalMemory() / (1024 * 1024);

        System.gc();

        long afterFree = runtime.freeMemory() / (1024 * 1024);
        long afterTotal = runtime.totalMemory() / (1024 * 1024);

        long reclaimed = afterFree - beforeFree;

        return String.format("🗑️  Garbage collection requested.\n" +
                        "   Before: %d MB used / %d MB total\n" +
                        "   After:  %d MB used / %d MB total\n" +
                        "   Reclaimed approximately: %d MB",
                beforeTotal - beforeFree, beforeTotal,
                afterTotal - afterFree, afterTotal,
                reclaimed > 0 ? reclaimed : 0);
    }
}
