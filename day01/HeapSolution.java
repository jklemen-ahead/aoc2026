package day01;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import util.AOCInput;
import util.AOCSolution;

//        top3    topk      
// time   O(n)    O(nlogk)
// space  O(n)    O(n + k)
public class HeapSolution implements AOCSolution {
  public static final int TOP_K = 3;

  final List<Integer> intList;
  final int[] countsOfNum;

  public HeapSolution(AOCInput input) {
    this.intList = input.asListInt();
    this.countsOfNum = new int[1000];
    for (int num : intList) {
      countsOfNum[num]++;
    }
  }

  public String part1() {
    return topK(
      Comparator.comparingInt((Integer num) -> countsOfNum[num])
    );
  }

  public String part2() {
    return topK(
      Comparator.comparingInt((Integer num) -> -countsOfNum[num])
    );
  }

  private String topK(Comparator<Integer> heapComp) {
    // We can efficiently find the top k items in a list with a min-heap (or max-heap)
    PriorityQueue<Integer> topKHeap = new PriorityQueue<>(heapComp);

    for (int num = 0; num < countsOfNum.length; num++) {
      if (countsOfNum[num] == 0) {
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