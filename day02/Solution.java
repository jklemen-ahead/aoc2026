package day02;

import java.util.Map;

import util.AOCSolution;
import util.RunnerOptions;

//        ROYGBV    alphabet of size k  
// time   O(n)      O(n + k^2 + k)
// space  O(1)      O(k^2)
public class Solution implements AOCSolution {
  final static char[] ROYGBV = {'r', 'o', 'y', 'g', 'b', 'v'};
  final static Map<Character, Integer> INDEXES = Map.of(
    'r', 0, 'o', 1, 'y', 2, 'g', 3, 'b', 4, 'v', 5
  );

  final int[][] distanceMap;
  final String steps;

  public Solution(RunnerOptions options) {
    this.steps = options.getAOCInput().asFirstLineString();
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

  /*
    In part 1, use our precomputed distance map over the list of steps
    to get the total distance.
  */
  public String part1() {
    long total = 0;

    char prevStep = 'r';
    for (int c = 0; c < steps.length(); c++) {
      char nextStep = steps.charAt(c);

      int p = INDEXES.get(prevStep);
      int n = INDEXES.get(nextStep);
      total += distanceMap[p][n];

      prevStep = nextStep;
    }
  
    return String.valueOf(total);
  }

  /*
    For part 2, we will always go furthest by stepping in roygbv order.
    - Bucket sort by keeping counts of each letter.
    - INDEXES ensures we traverse the sorted letters in the proper order.
    - After counting, we can do math faster than traversing the list a 2nd time.
      - For k copies of a letter, at most 1 will step from a different letter, with distance < 6.
      - All remaining (k-1) steps between the same letter have distance 6.
      - Iterate over the colors, performing this math
  */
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
      
      int p = INDEXES.get(prevStep);
      int n = INDEXES.get(nextStep);
      total += distanceMap[p][n];

      stepCount--;
      prevStep = nextStep;

      p = INDEXES.get(prevStep);
      n = INDEXES.get(nextStep);
      total += stepCount * distanceMap[p][n];
    }

    return String.valueOf(total);
  }
}