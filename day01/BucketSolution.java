package day01;

import util.AOCInput;

public class BucketSolution extends HeapSolution {
  private int maxProduct;
  private int minProduct;

  public BucketSolution(AOCInput input) {
    super(input);

    int[] countsToItems = new int[4000];
    for (int c = 0; c < countMap.length; c+=4) {
      int index = countsToItems[4 * countMap[c]];
      if (index < TOP_K) {
        countsToItems[4 * countMap[c] + index + 1] = c;
        countsToItems[4 * countMap[c]]++;
      }
    }

    this.maxProduct = 1;
    this.minProduct = 1;

    int maxCollected = 0;
    int minCollected = 0;

    int bucketCount = countsToItems.length / 4;
    for (int c = bucketCount - 1; c > -1; c--) {
      if (maxCollected == TOP_K && minCollected == TOP_K) {
        break;
      }

      int max = c;
      int min = bucketCount - c;

      if (maxCollected < TOP_K && countsToItems[4 * max] != 0) {
        int numMaxToUse = Math.min(TOP_K - maxCollected, countsToItems[4 * max]);
        for (int a = 1; a < 1 + numMaxToUse; a++, maxCollected++) {
          maxProduct *= countsToItems[4 * max + a];
        }
      }

      if (minCollected < TOP_K && countsToItems[4 * min] != 0) {
        int numMinToUse = Math.min(TOP_K - minCollected, countsToItems[4 * min]);
        for (int a = 1; a < 1 + numMinToUse; a++, minCollected++) {
          minProduct *= countsToItems[4 * min + a];
        }
      }
    }
  }

  public String part1() {
    return String.valueOf(maxProduct);
  }

  public String part2() {
    return String.valueOf(minProduct);
  }
}