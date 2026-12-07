package day05;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import util.AOCSolution;
import util.RunnerOptions;

public class Solution implements AOCSolution {
  public static final int MAX_OPS = 3;

  final List<Operation> operations;
  final int debugLevel;

  public Solution(RunnerOptions options) {
    this.debugLevel = options.debugLevel();
    String[] rawOperations = options.getAOCInput()
      .asFirstLineString()
      .split(" ");

    this.operations = new ArrayList<>(rawOperations.length);
    for (String rawOperation : rawOperations) {
      this.operations.add(
        Microwave.getOperation(rawOperation)
      );
    }

    if (debugLevel > 0) {
      System.out.println(operations);
    }
  }
  
  public String microwave(boolean useLimit) {
    HashSet<String> memo = new HashSet<String>();
    Set<Integer> results = new HashSet<>();

    Deque<StringBuilder> candidates = new ArrayDeque<>();
    candidates.offer(new StringBuilder("0"));

    int depth = 0;
    while (!candidates.isEmpty()) {
      int sizeBefore = results.size();

      // Drain all candidates at a given level
      for (int c = candidates.size(); c > 0; c--) {
        StringBuilder answer = candidates.poll();

        // Check if we've already operated on this number
        String answerStr = answer.toString();
        if (memo.contains(answerStr)) {
          continue;
        }

        memo.add(answerStr);

        for (Operation op : operations) {
          StringBuilder newAnswer = new StringBuilder(answer);

          /// Operate, and if it had no effect, don't add as a new candidate
          boolean success = op.operate(newAnswer);

          if (debugLevel >= 1) {
            System.out.println(answer + " + " + op + " = " + newAnswer);
          }

          if (!success) {
            continue;
          }

          // If we've already seen this new answer, skip it
          String newAnswerStr = newAnswer.toString();
          if (memo.contains(newAnswerStr)) {
            continue;
          }

          if (newAnswer.length() > 0) {
            results.add(
              Integer.valueOf(newAnswerStr)
            );
          }

          if (!useLimit || depth < MAX_OPS) {
            candidates.offer(newAnswer);
          }
        }
      }

      // If nothing on this level added a solution, nothing below it will
      if (results.size() == sizeBefore) {
        break;
      }

      depth++;
      if (useLimit && depth == MAX_OPS) {
        break;
      }
    }

    if (debugLevel > 0) {
      System.out.println("Number of results: "+ results.size());
    }

    int sum = 0;
    for (int result : results) {
      sum += result;
    }

    return String.valueOf(sum);
  }

  public String part1() {
    return microwave(true);
  }

  public String part2() {
    return microwave(false);
  }
}
