package day04;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;

import util.AOCSolution;
import util.RunnerOptions;

/*
??bg?v??        <- valid split; no conflicts (original barcode)
??bg  ?v??      <- valid split; no conflicts (letters on each side correspond with "?")
??  bg  ?v  ??  <- ! invalid split; letters overlap (bg, ?v)
??? ?bg ?v? ???         expanded
????  ??bg  ?v??  ????  expanded
[??bg]

rrr??grr??????
rrr??gr r??????
rrr? ?gr? r??? ????   <- ! invalid split; letters overlap (rrrr?, ?gr?)
rrr?? ??gr? r???? ?????       expanded
rrr???  ???gr?  r?????  ????? expanded
[rrr???]

o??v???y
o??v  ???y  <- ! invalid split; letters overlap
o??v? ????y  <- ! invalid split; letters overlap

*/
public class Part2 implements AOCSolution {
  final char[] barcode;
  final char[] alphabet;
  final int alphabetSize;
  final int debugLevel;
  
  public Part2(RunnerOptions options) {
    this.barcode = options.getAOCInput().asCharArray(); 
    this.alphabet = new char[9];
    this.debugLevel = options.debugLevel();

    char[] uniques = new char[26];
    for (char c : barcode) {
      if (c == '?') continue;
      uniques[c - 'a'] = c;
    }

    int alphabetSize = 0;
    for (int u = 0; u < uniques.length; u++) {
      if (uniques[u] == 0) continue;

      this.alphabet[alphabetSize] = uniques[u];
      alphabetSize++;
    }

    this.alphabetSize = alphabetSize;

    if (debugLevel >= 1) {
      System.out.println(Arrays.toString(alphabet) + " --- " + new String(barcode));
    }
  }

  public String solve() {
    if (alphabetSize <= 1) {
      return "1";
    }

    if (debugLevel > 0) {
      System.out.println("Finding solution: " + Arrays.toString(alphabet) + " - " + new String(barcode));
    }

    StringBuilder best = findNontrivialSlug();
    if (debugLevel == 1) {
      System.out.println("Best: " + best.toString());
    }

    return String.valueOf(best.length());
  }

  boolean[] contains = new boolean[6];
  Map<Character, Integer> indexes = Map.of('r', 0, 'o', 1, 'y', 2, 'g', 3, 'b', 4, 'v', 5);
  
  StringBuilder findNontrivialSlug() {
    HashSet<Character> used = new HashSet<Character>();
    HashSet<String> seen = new HashSet<>();
    Deque<StringBuilder> candidates = new ArrayDeque<>();
    candidates.offer(new StringBuilder());

    int depth = 0;
    while (!candidates.isEmpty()) {
      System.out.println("Next level: " + candidates.size());
      for (int c = candidates.size(); c > 0; c--) {
        StringBuilder sb = candidates.poll();
        if (sb.length() > barcode.length) {
          continue;
        }

        String candidate = sb.toString();
        if (seen.contains(candidate) && used.size() >= alphabet.length) {
          continue;
        }

        StringBuilder clones = new StringBuilder(candidate);
        if (clones.length() > 0) {
          while (clones.length() < barcode.length) {
            seen.add(clones.toString());
            clones.append(candidate);
          }
        }

        if (clones.length() >= barcode.length) {
          seen.add(
            clones.substring(0, barcode.length)
          );
        }

        if (debugLevel >= 3) {
          System.out.println(depth + " " + candidate);
        }

        if (Match.matches(barcode, sb)) {
          return sb;
        }

        char nextCharToMatch = barcode[sb.length()];
        for (int a = 0; a < alphabetSize; a++) {
          if (nextCharToMatch != '?' && alphabet[a] != nextCharToMatch) {
            continue;
          }

          used.add(alphabet[a]);

          candidates.offer(
            new StringBuilder(sb).append(alphabet[a])
          );
        }
      }
      if (debugLevel > 1) {
        System.out.println(seen);
        System.out.println();
      }
      depth++;
      // if (depth > 10) {
      //   break;
      // }
    }

    return new StringBuilder(alphabet[1]);
  }

  public String part1() {
    return "";
  }

  public String part2() {
    return solve();
  }
}