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

  public String asFirstLineString() {
    return lines.get(0);
  }

  public List<Integer> asListInt() {
    return lines.stream()
      .map(this::parseInteger)
      .collect(Collectors.toList());
  }

  public char[][] asCharGrid() {
    return lines.stream()
      .map(String::toCharArray)
      .toArray(char[][]::new);
  }

  public char[] asCharArray() {
    return String.join("", lines).toCharArray();
  }

  public int[][] asIntGrid() {
    return lines.stream()
      .map(line -> line.chars().map(Character::getNumericValue).toArray())
      .toArray(int[][]::new);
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
