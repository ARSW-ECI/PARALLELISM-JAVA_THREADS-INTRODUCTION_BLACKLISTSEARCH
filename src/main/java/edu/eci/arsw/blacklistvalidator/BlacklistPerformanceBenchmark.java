package edu.eci.arsw.blacklistvalidator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

public class BlacklistPerformanceBenchmark {

    private static final String DEFAULT_IP = "202.24.34.55";
    private static final String CSV_FILE = "target/blacklist-benchmark.csv";

    private final HostBlackListsValidator validator;
    private final String ipAddress;

    public BlacklistPerformanceBenchmark() {
        this(DEFAULT_IP);
    }

    public BlacklistPerformanceBenchmark(String ipAddress) {
        this.validator = new HostBlackListsValidator();
        this.ipAddress = ipAddress;
    }

    public BenchmarkResult run(int threadCount) throws InterruptedException, IOException {
        int availableProcessors = Runtime.getRuntime().availableProcessors();

        System.out.println("Running blacklist validation benchmark");
        System.out.println("IP address: " + ipAddress);
        System.out.println("Available processors: " + availableProcessors);
        System.out.println("Review CPU and memory usage in jVisualVM while each run executes.");
        System.out.println();
        System.out.println("Starting experiment with " + threadCount + " threads");

        BenchmarkResult result = runSingleExperiment(threadCount);
        System.out.printf(Locale.US, "%-12s %-15s %-15s %-20s%n", "Threads", "Time (ms)", "Hits", "Occurrences");
        System.out.printf(Locale.US, "%-12d %-15.3f %-15d %-20s%n",
                result.threadCount,
                result.elapsedMillis,
                result.occurrences.size(),
                formatOccurrences(result.occurrences));

        appendCsv(result, availableProcessors);
        System.out.println();
        System.out.println("CSV updated at " + Paths.get(CSV_FILE).toAbsolutePath());
        return result;
    }

    private BenchmarkResult runSingleExperiment(int threadCount) throws InterruptedException {
        long start = System.nanoTime();
        List<Integer> occurrences = validator.checkHost(ipAddress, threadCount);
        long elapsed = System.nanoTime() - start;
        return new BenchmarkResult(threadCount, elapsed / 1_000_000.0, occurrences);
    }

    private void appendCsv(BenchmarkResult result, int availableProcessors) throws IOException {
        Path csvPath = Paths.get(CSV_FILE);
        Path parent = csvPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        boolean writeHeader = !Files.exists(csvPath) || Files.size(csvPath) == 0;
        try (BufferedWriter writer = Files.newBufferedWriter(
                csvPath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            if (writeHeader) {
                writer.write("timestamp,available_processors,thread_count,elapsed_ms,blacklist_hits");
                writer.newLine();
            }
            writer.write(String.format(Locale.US, "%s,%d,%d,%.3f,%d",
                    DateTimeFormatter.ISO_INSTANT.format(Instant.now()),
                    availableProcessors,
                    result.threadCount,
                    result.elapsedMillis,
                    result.occurrences.size()));
            writer.newLine();
        }
    }

    private String formatOccurrences(List<Integer> occurrences) {
        if (occurrences.size() <= 10) {
            return occurrences.toString();
        }
        return occurrences.size() + " occurrences";
    }

    private static final class BenchmarkResult {
        private final int threadCount;
        private final double elapsedMillis;
        private final List<Integer> occurrences;

        private BenchmarkResult(int threadCount, double elapsedMillis, List<Integer> occurrences) {
            this.threadCount = threadCount;
            this.elapsedMillis = elapsedMillis;
            this.occurrences = occurrences;
        }
    }
}
