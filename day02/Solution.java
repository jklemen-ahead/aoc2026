package day02;

import java.util.HashMap;
import java.util.Map;

import util.AOCInput;
import util.AOCSolution;

public class Solution implements AOCSolution {
  final static char[] ROYGBV = {'r', 'o', 'y', 'g', 'b', 'v'};
  final static Map<Character, Integer> INDEXES = Map.of(
    'r', 0, 'o', 1, 'y', 2, 'g', 3, 'b', 4, 'v', 5
  );

  final int[][] distanceMap;
  final String steps;

  public Solution(AOCInput input) {
    this.steps = input.asOneLineString();
    this.distanceMap = new int[6][6];

    for (int i = 0; i < ROYGBV.length; i++) {
      char c1 = ROYGBV[i];
      for (int j = 0; j < ROYGBV.length; j++) {
        char c2 = ROYGBV[j];

        int jDist = j;
        if (j <= i) {
          jDist += 6;
        }

        int distance = jDist - i;
        distanceMap[INDEXES.get(c1)][INDEXES.get(c2)] = distance;
      }
    }
  }

  public String part1() {
    long total = 0;

    char prevStep = 'r';
    for (int c = 0; c < steps.length(); c++) {
      char nextStep = steps.charAt(c);

      total += distanceMap[INDEXES.get(prevStep)][INDEXES.get(nextStep)];

      prevStep = nextStep;
    }
  
    return String.valueOf(total);
  }

  public String part2() {
    int[] counts = new int[6];
    for (int c = 0; c < steps.length(); c++) {
      char chr = steps.charAt(c);
      counts[INDEXES.get(chr)]++;
    }

    long total = 0;
    char prevStep = 'r';
    for (int i = 0; i > -ROYGBV.length; i--) {
      int color = (ROYGBV.length + i) % 6;
      if (counts[color] == 0) {
        continue;
      }

      char nextStep = ROYGBV[color];
      int stepCount = counts[color];
      
      total += distanceMap[INDEXES.get(prevStep)][INDEXES.get(nextStep)];

      stepCount--;
      prevStep = nextStep;

      total += stepCount * distanceMap[INDEXES.get(prevStep)][INDEXES.get(nextStep)];
    }

    return String.valueOf(total);
  }
}