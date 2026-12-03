package util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public record RunnerOptions(
  Path directory,
  Path inputFile,
  int debugLevel,
  boolean benchmark,
  boolean help,
  List<String> solutions
) {
  private static final String DEFAULT_FILENAME = "input.txt";
  private static final int MAX_POSITIONAL_ARGUMENTS = 2;

  public static final String USAGE = """
    Usage: Runner [options] <directory> [filename]

    Runs part 1 and part 2 of every solution registered for <directory>.

    Arguments:
      <directory>  Day folder to run, such as day01
      [filename]   Input file inside the folder (default: input.txt)

    Options:
      -s <name>   Run only the named solution, repeatable (default: all)
      -b          Print average time and memory per run for setup and each part
      -d [level]  Show additional debug logging with [level] verbosity (values: 1-9)
      -h          Show this message
    """;

  public static RunnerOptions parse(String[] args) {
    int debugLevel = 0;
    boolean help = false;
    boolean benchmark = false;

    List<String> solutions = new ArrayList<>();
    List<String> positional = new ArrayList<>();

    ListIterator<String> remaining = Arrays.asList(args).listIterator();
    while (remaining.hasNext()) {
      String arg = remaining.next();
      switch (arg) {
        case "-b":
          benchmark = true;
          break;
        case "-d":
          debugLevel = 1;
          if (remaining.hasNext()) {
            String next = remaining.next();
            if (next.length() == 1 && Character.isDigit(next.charAt(0))) {
              try {
                debugLevel = Math.max(1, Integer.parseInt(next));
              } catch (NumberFormatException e) {
                // Nothing to do. Just leave the debugLevel at a default of 1.
              }
            } else {
              remaining.previous();
            }
          }
          break;
        case "-h":
          help = true;
          break;
        case "-s":
          if (!remaining.hasNext()) {
            throw new IllegalArgumentException("Missing solution name after " + arg);
          }
          solutions.add(remaining.next());
          break;
        default:
          if (arg.startsWith("-")) {
            throw new IllegalArgumentException("Unknown option: " + arg);
          }
          positional.add(arg);
          break;
      }
    }

    if (positional.isEmpty()) {
      throw new IllegalArgumentException("No directory path provided");
    }

    if (positional.size() > MAX_POSITIONAL_ARGUMENTS) {
      throw new IllegalArgumentException("Too many arguments: " + String.join(" ", positional));
    }

    Path directory = Paths.get(positional.get(0));
    if (!Files.isDirectory(directory)) {
      throw new IllegalArgumentException("Directory does not exist: " + directory);
    }

    String filename = positional.size() == MAX_POSITIONAL_ARGUMENTS
      ? positional.get(1)
      : DEFAULT_FILENAME
    ;

    Path inputFile = directory.resolve(filename);
    if (!Files.exists(inputFile)) {
      throw new IllegalArgumentException("File does not exist: " + inputFile);
    }

    RunnerOptions options = new RunnerOptions(
      directory, inputFile, debugLevel, benchmark, help, List.copyOf(solutions)
    );
    
    return options;
  }

  public String problemName() {
    return directory.getFileName().toString();
  }

  public AOCInput getAOCInput() {
    return new AOCInput(inputFile);
  }

  public boolean debug() {
    return debugLevel > 0;
  }
}
