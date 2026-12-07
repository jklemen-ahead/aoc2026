package day04;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import util.AOCSolution;
import util.RunnerOptions;

public class Part1 implements AOCSolution {
  final char[][] alphabets;
  final char[][] barcodes;
  final int debugLevel;

  record DequeData(StringBuilder sb, int uniqueCount) {}
  
  public Part1(RunnerOptions options) {
    this.barcodes = options.getAOCInput().asCharGrid(); 
    this.alphabets = new char[this.barcodes.length][9];
    this.debugLevel = options.debugLevel();

    char[] uniques = new char[26];
    for (int b = 0; b < barcodes.length; b++) {
      char[] barcode = barcodes[b];
      for (char c : barcode) {
        if (c == '?') continue;
        uniques[c - 'a'] = c;
      }

      this.alphabets[b][0] = '0';
      for (int u = 0; u < uniques.length; u++) {
        if (uniques[u] == 0) continue;

        char idx = this.alphabets[b][0];
        this.alphabets[b][1 + (idx - '0')] = uniques[u];
        this.alphabets[b][0] = (char) (idx + 1);
      }

      if (debugLevel >= 1) {
        System.out.println(Arrays.toString(alphabets[b]) + " --- " + new String(barcode));
      }

      Arrays.fill(uniques, '\0');
    }
  }

  public String solve() {
    List<String> slugs = new ArrayList<>(barcodes.length);

    for (int b = 0; b < barcodes.length; b++) {
      char[] alphabet = alphabets[b];
      if (alphabet[0] == '0') {
        slugs.add("*");
        continue;
      }

      if (alphabet[0] == '1') {
        slugs.add(String.valueOf(alphabet[1]));
        continue;
      }

      char[] barcode = barcodes[b];
      StringBuilder bob = new StringBuilder(8);
      StringBuilder best = new StringBuilder(new String(barcode));
      if (debugLevel > 0) {
        System.out.println("Finding solution: " + Arrays.toString(alphabet) + " - " + new String(barcode));
      }

      findNontrivialSlug(alphabet, barcode, bob, best);
      slugs.add(best.toString());
    }

    int totalLength = 0;
    for (int s = 0; s < slugs.size(); s++) {
      if (debugLevel >= 2) {
        System.out.println(Arrays.toString(barcodes[s]) + " -- " + slugs.get(s));
      }
      totalLength += slugs.get(s).length();
    }

    return String.valueOf(totalLength);
  }

  void findNontrivialSlug(char[] alphabet, char[] barcode, StringBuilder bob, StringBuilder best) {
    if (bob.length() >= best.length()) return;

    if (debugLevel >= 3) {
      System.out.println(bob.toString());
    }

    if (Match.matches(barcode, bob) && bob.length() < best.length()) {
      best.setLength(bob.length());
      for (int b = 0; b < bob.length(); b++) {
        best.setCharAt(b, bob.charAt(b));
      }
    }

    for (int a = 1; a < 1 + alphabet[0] - '0'; a++) {
      char fixedChar = barcode[bob.length()];
      if (fixedChar != '?' && fixedChar != alphabet[a]) continue;
      
      bob.append(alphabet[a]);
      findNontrivialSlug(alphabet, barcode, bob, best);
      bob.deleteCharAt(bob.length() - 1);
    }
  }

  public String part1() {
    return solve();
  }

  public String part2() {
    return "";
  }
}