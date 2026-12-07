package day04;

public class Match {
  static boolean matches(char[] barcode, StringBuilder bob) {
    if (bob.length() == 0) {
      return false;
    }

    for (int b = 0; b < barcode.length; b++) {
      if (barcode[b] == '?') continue;

      if (barcode[b] != bob.charAt(b % bob.length())) {
        return false;
      }
    }

    return true;
  }
}
