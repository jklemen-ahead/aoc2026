import java.util.function.Supplier;

import util.AOCException;
import util.AOCInput;
import util.AOCSolution;
import util.Benchmark;
import util.RunnerOptions;
import util.Solutions;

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
    if (RunnerOptions.isHelpRequested(args)) {
      System.out.print(RunnerOptions.USAGE);
      return;
    }

    RunnerOptions options = RunnerOptions.parse(args);
    AOCInput input = new AOCInput(options.inputFile());
    Supplier<AOCSolution> constructor = () -> Solutions.create(options.problemName(), input);

    if (options.benchmark()) {
      Benchmark.run(constructor);
    } else {
      printResults(constructor.get());
    }
  }

  private static void printResults(AOCSolution solution) {
    System.out.println("Part 1: " + solution.part1());
    System.out.println("Part 2: " + solution.part2());
  }
}
