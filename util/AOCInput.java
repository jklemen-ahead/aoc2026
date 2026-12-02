package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class AOCInput {
  private final List<String> lines;

  public AOCInput(Path filePath) {
    this.lines = readLines(filePath);
  }

  public List<String> asListString() {
    return lines;
  }

  public String asOneLineString() {
    return lines.get(0);
  }

  public List<Integer> asListInt() {
    return lines.stream()
      .map(this::parseInteger)
      .collect(Collectors.toList());
  }

  private static List<String> readLines(Path filePath) {
    try {
      return List.copyOf(Files.readAllLines(filePath));
    } catch (IOException e) {
      throw new AOCException.FileCouldNotBeRead(e);
    }
  }

  private int parseInteger(String line) {
    try {
      return Integer.parseInt(line.trim());
    } catch (NumberFormatException e) {
      throw new AOCException.FileIsNotAListOfIntegers();
    }
  }
}
