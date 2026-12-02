package util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public record RunnerOptions(Path directory, String filename, boolean benchmark, List<String> solutions) {
  public static final String USAGE = """
    Usage: Runner [options] <directory> [filename]

    Runs part 1 and part 2 of every solution registered for <directory>.

    Arguments:
      <directory>  Day folder to run, such as day01
      [filename]   Input file inside the folder (default: input.txt)

    Options:
      -s, --solution <name>  Run only the named solution, repeatable (default: all)
      -b, --benchmark        Print average time and memory per run for setup and each part
      -h, --help             Show this message
    """;

  private static final String DEFAULT_FILENAME = "input.txt";
  private static final int MAX_POSITIONAL_ARGUMENTS = 2;

  public static boolean isHelpRequested(String[] args) {
    return Arrays.stream(args).anyMatch(arg -> arg.equals("-h") || arg.equals("--help"));
  }

  public static RunnerOptions parse(String[] args) {
    boolean benchmark = false;
    List<String> solutions = new ArrayList<>();
    List<String> positional = new ArrayList<>();

    Iterator<String> remaining = Arrays.asList(args).iterator();
    while (remaining.hasNext()) {
      String arg = remaining.next();
      switch (arg) {
        case "-b":
        case "--benchmark":
          benchmark = true;
          break;
        case "-s":
        case "--solution":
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
    String filename = positional.size() == MAX_POSITIONAL_ARGUMENTS ? positional.get(1) : DEFAULT_FILENAME;
    RunnerOptions options = new RunnerOptions(directory, filename, benchmark, List.copyOf(solutions));
    options.requireInputFileToExist();
    return options;
  }

  public Path inputFile() {
    return directory.resolve(filename);
  }

  public String problemName() {
    return directory.getFileName().toString();
  }

  private void requireInputFileToExist() {
    if (!Files.isDirectory(directory)) {
      throw new IllegalArgumentException("Directory does not exist: " + directory);
    }
    if (!Files.exists(inputFile())) {
      throw new IllegalArgumentException("File does not exist: " + inputFile());
    }
  }
}
