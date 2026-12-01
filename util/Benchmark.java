package util;

import java.lang.management.ManagementFactory;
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

  public static void run(Supplier<AOCSolution> constructor) {
    AOCSolution solution = constructor.get();

    Measurement setup = measure(constructor);
    Measurement part1 = measure(solution::part1);
    Measurement part2 = measure(solution::part2);

    System.out.printf("%-8s%12s%14s%14s%n", "", "Runs", "Time/op", "Memory/op");
    printRow("Setup", setup);
    printRow("Part 1", part1);
    printRow("Part 2", part2);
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

  private static void printRow(String label, Measurement measurement) {
    System.out.printf(
      "%-8s%12d%11.1f µs%11.2f KB%n",
      label,
      measurement.runs(),
      measurement.nanosPerRun() / NANOS_PER_MICRO,
      measurement.bytesPerRun() / BYTES_PER_KILOBYTE
    );
  }
}
