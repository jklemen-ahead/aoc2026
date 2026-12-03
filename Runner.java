import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import util.AOCException;
import util.AOCInput;
import util.AOCSolution;
import util.Benchmark;
import util.RunnerOptions;
import util.Solutions;
import util.Solutions.Variant;

class Runner {
  private static final int FAILURE_EXIT_CODE = 1;

  public static void main(String[] args) {
    try {
      execute(args);
    } catch (IllegalArgumentException | AOCException e) {
      System.err.println("Error: " + e.getMessage());
      System.err.println("Run with --help for usage.");
      System.exit(FAILURE_EXIT_CODE);
    }
  }

  private static void execute(String[] args) {
    RunnerOptions options = RunnerOptions.parse(args);
    if (options.help()) {
      System.out.print(RunnerOptions.USAGE);
      return;
    }
    List<Variant> variants = Solutions.variants(options.problemName(), options.solutions());

    if (options.benchmark()) {
      Benchmark.run(constructors(variants, options));
    } else {
      printResults(variants, options);
    }
  }

  private static Map<String, Supplier<AOCSolution>> constructors(List<Variant> variants, RunnerOptions options) {
    Map<String, Supplier<AOCSolution>> constructors = new LinkedHashMap<>();
    for (Variant variant : variants) {
      constructors.put(variant.name(), () -> variant.create(options));
    }
    return constructors;
  }

  private static void printResults(List<Variant> variants, RunnerOptions options) {
    boolean labeled = variants.size() > 1;
    for (Variant variant : variants) {
      AOCSolution solution = variant.create(options);
      if (labeled) {
        System.out.println(variant.name() + ":");
      }
      System.out.println("Part 1: " + solution.part1());
      System.out.println("Part 2: " + solution.part2());
    }
  }
}
