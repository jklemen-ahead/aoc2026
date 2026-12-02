package day01;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import util.AOCInput;
import util.AOCSolution;

public class HeapSolution implements AOCSolution {
  public static final int TOP_K = 3;

  final List<Integer> intList;
  final int[] countMap;

  public HeapSolution(AOCInput input) {
    this.intList = input.asListInt();
    this.countMap = new int[1000];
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
      if (countMap[num] == 0) {
        continue;
      }
      
      Integer top = topKHeap.peek();
      if (top == null || heapComp.compare(num, top) > 0) {
        topKHeap.offer(num);
      }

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