package day04;

import util.AOCSolution;
import util.RunnerOptions;

public class Solution implements AOCSolution {
  final Part1 part1;
  final Part2 part2;
  
  public Solution(RunnerOptions options) {
    this.part1 = new Part1(options);
    this.part2 = new Part2(options);
  }

  public String part1() {
    return part1.solve();
  }

  public String part2() {
    return part2.solve();
  }
}