package day01;

import util.RunnerOptions;

// O(n)
public class BucketSolution extends HeapSolution {
  private int maxProduct;
  private int minProduct;

  public BucketSolution(RunnerOptions options) {
    super(options);

    int[] countsToItems = new int[4000];
    for (int c = 1; c < countsOfNum.length; c++) {
      int count = countsOfNum[c];
      if (count == 0) {
        continue;
      }

      int index = countsToItems[4 * count];
      if (index < TOP_K) {
        countsToItems[4 * count + index + 1] = c;
        countsToItems[4 * count]++;
      }
    }

    this.maxProduct = 1;
    this.minProduct = 1;

    int maxCollected = 0;
    int minCollected = 0;

    int bucketCount = countsToItems.length / 4;
    for (int c = bucketCount - 1; c > 0; c--) {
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