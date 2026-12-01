package day01;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import util.AOCInput;
import util.AOCSolution;

public class Solution implements AOCSolution {
  public static final int TOP_K = 3;

  private final List<Integer> intList;
  private final int[] countMap;

  public Solution(AOCInput input) {
    this.intList = input.asListInt();

    // Precompute a frequency map of counts
    // 57:6, 55:1, 76:4, etc
    countMap = new int[1000];
    for (int num : intList) {
      countMap[num]++;
    }
  }

  public String part1() {
    return topK(
      Comparator.comparingInt((Integer num) -> countMap[num])
    );
  }

  public String part2() {
    return topK(
      Comparator.comparingInt((Integer num) -> -countMap[num])
    );
  }

  private String topK(Comparator<Integer> heapComp) {
    // We can efficiently find the top k items in a list with a min-heap (or max-heap)
    PriorityQueue<Integer> topKHeap = new PriorityQueue<>(heapComp);

    for (int num = 0; num < countMap.length; num++) {
      topKHeap.offer(num);

      if (topKHeap.size() > TOP_K) {
        topKHeap.poll();
      }
    }

    // Multiply all values in the top heap together
    int product = 1;
    for (int num : topKHeap) {
      product *= num;
    }

    return String.valueOf(product);
  }
}