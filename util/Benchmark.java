package util;

import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.sun.management.ThreadMXBean;

public final class Benchmark {
  private static final ThreadMXBean THREADS = (ThreadMXBean) ManagementFactory.getThreadMXBean();
  private static final long WARMUP_NANOS = 300_000_000L;
  private static final long TARGET_NANOS = 1_000_000_000L;
  private static final long MAX_RUNS = 1_000_000_000L;
  private static final long MAX_GROWTH_FACTOR = 100;
  private static final double GROWTH_MARGIN = 1.2;
  private static final double NANOS_PER_MICRO = 1_000.0;
  private static final double BYTES_PER_KILOBYTE = 1024.0;
  private static final String NAME_HEADING = "Solution";
  private static final int NAME_COLUMN_GAP = 2;

  private static Object sink;

  private record Measurement(long runs, long nanos, long allocatedBytes) {
    double nanosPerRun() {
      return (double) nanos / runs;
    }

    double bytesPerRun() {
      return (double) allocatedBytes / runs;
    }
  }

  private Benchmark() {}

  public static void run(Map<String, Supplier<AOCSolution>> constructors) {
    int nameWidth = nameColumnWidth(constructors);
    String headerFormat = "%-" + nameWidth + "s%-8s%12s%14s%14s%n";
    String rowFormat = "%-" + nameWidth + "s%-8s%12s%11.1f µs%11.2f KB%n";

    System.out.printf(headerFormat, NAME_HEADING, "", "Runs", "Time/op", "Memory/op");
    constructors.forEach((name, constructor) -> runSolution(rowFormat, name, constructor));
  }

  private static void runSolution(String rowFormat, String name, Supplier<AOCSolution> constructor) {
    AOCSolution solution = constructor.get();

    Measurement setup = measure(constructor);
    printRow(rowFormat, name, "Setup", setup);
    Measurement part1 = measure(solution::part1);
    printRow(rowFormat, name, "Part 1", part1);
    Measurement part2 = measure(solution::part2);
    printRow(rowFormat, name, "Part 2", part2);
    printTotal(rowFormat, name, List.of(setup, part1, part2));
  }

  private static int nameColumnWidth(Map<String, Supplier<AOCSolution>> constructors) {
    int longestName = constructors.keySet().stream().mapToInt(String::length).max().orElse(0);
    return Math.max(NAME_HEADING.length(), longestName) + NAME_COLUMN_GAP;
  }

  private static Measurement measure(Supplier<?> operation) {
    warmUp(operation);

    long runs = 1;
    Measurement measurement = timeRuns(operation, runs);
    while (measurement.nanos() < TARGET_NANOS && runs < MAX_RUNS) {
      runs = nextRunCount(measurement);
      measurement = timeRuns(operation, runs);
    }
    return measurement;
  }

  private static void warmUp(Supplier<?> operation) {
    long deadline = System.nanoTime() + WARMUP_NANOS;
    while (System.nanoTime() < deadline) {
      sink = operation.get();
    }
  }

  private static Measurement timeRuns(Supplier<?> operation, long runs) {
    long allocatedBefore = allocatedBytes();
    long start = System.nanoTime();
    for (long run = 0; run < runs; run++) {
      sink = operation.get();
    }
    long nanos = System.nanoTime() - start;
    return new Measurement(runs, nanos, allocatedBytes() - allocatedBefore);
  }

  private static long nextRunCount(Measurement previous) {
    double predicted = (double) TARGET_NANOS * previous.runs() / Math.max(previous.nanos(), 1);
    long grown = (long) (predicted * GROWTH_MARGIN);
    long ceiling = Math.min(previous.runs() * MAX_GROWTH_FACTOR, MAX_RUNS);
    return Math.min(Math.max(grown, previous.runs() + 1), ceiling);
  }

  private static long allocatedBytes() {
    return THREADS.getThreadAllocatedBytes(Thread.currentThread().threadId());
  }

  private static void printRow(String rowFormat, String name, String stage, Measurement measurement) {
    printLine(
      rowFormat,
      name,
      stage,
      String.valueOf(measurement.runs()),
      measurement.nanosPerRun(),
      measurement.bytesPerRun()
    );
  }

  private static void printTotal(String rowFormat, String name, List<Measurement> stages) {
    double nanosPerRun = stages.stream().mapToDouble(Measurement::nanosPerRun).sum();
    double bytesPerRun = stages.stream().mapToDouble(Measurement::bytesPerRun).sum();
    printLine(rowFormat, name, "Total", "", nanosPerRun, bytesPerRun);
  }

  private static void printLine(
    String rowFormat,
    String name,
    String stage,
    String runs,
    double nanosPerRun,
    double bytesPerRun
  ) {
    System.out.printf(
      rowFormat,
      name,
      stage,
      runs,
      nanosPerRun / NANOS_PER_MICRO,
      bytesPerRun / BYTES_PER_KILOBYTE
    );
  }
}
