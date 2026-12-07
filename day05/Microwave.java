package day05;

public class Microwave {
  public static Operation getOperation(String op) {
    // [bksp] [x->y]
    if (op.length() == 6) {
      if (op.charAt(1) == 'b') {
        return new Backspace();
      } else {
        return new Replace(op.charAt(1), op.charAt(4));
      }
    }

    // [oct]
    if (op.length() == 5) {
      return new Octal();
    }

    // [x]
    if (op.length() == 3) {
      return new Append(op.charAt(1));
    }
    
    // [*x] [/x]
    if (op.length() == 4) {
      int by = op.charAt(2) - '0';
      if (op.charAt(1) == '*') {
        return new Multiply(by);
      } else {
        return new Divide(by);
      }
    }

    return null;
  }

  public record Append(char digit) implements Operation {
    public boolean operate(StringBuilder sb) {
      sb.append(digit);

      // Appending would cause "overflow"; skip
      return Microwave.getNumSigDigits(sb) <= 4;
    }

    public String toString() {
      return "[" + digit + "]";
    }
  }
  
  public record Multiply(int digit) implements Operation {
    public boolean operate(StringBuilder sb) {
      if (sb.length() == 0) {
        return false;
      }

      if (digit == 1) {
        return false;
      }

      if (sb.length() == 1 && sb.charAt(0) == '0') {
        return false;
      }

      long val = Long.valueOf(sb.toString());
      val = val * digit;

      // Multiplying would cause "overflow"; skip
      if (val > 9999) {
        return false;
      }

      String newStr = String.valueOf(val);
      sb.replace(0, sb.length(), newStr);
      return true;
    }

    public String toString() {
      return "[*" + digit + "]";
    }
  }
  
  public record Divide(int digit) implements Operation {
    public boolean operate(StringBuilder sb) {
      if (sb.length() == 0) {
        return false;
      }

      if (digit == 1) {
        return false;
      }

      if (sb.length() == 1 && sb.charAt(0) == '0') {
        return false;
      }

      long val = Long.valueOf(sb.toString());
      val = val / digit;

      String newStr = String.valueOf(val);
      sb.replace(0, sb.length(), newStr);
      return true;
    }

    public String toString() {
      return "[/" + digit + "]";
    }
  }
  
  public record Replace(char from, char to) implements Operation {
    public boolean operate(StringBuilder sb) {
      boolean replaced = false;
      for (int c = 0; c < sb.length(); c++) {
        if (sb.charAt(c) == from) {
          sb.setCharAt(c, to);
          replaced = true;
        }
      }

      // Replacing would cause "overflow"; skip
      if (Microwave.getNumSigDigits(sb) > 4) {
        return false;
      }

      return replaced;
    }

    public String toString() {
      return "[" + from + "->" + to + "]";
    }
  }

  public record Backspace() implements Operation {
    public boolean operate(StringBuilder sb) {
      if (sb.length() == 0) {
        return false;
      }

      sb.deleteCharAt(sb.length() - 1);
      return true;
    }

    public String toString() {
      return "[bksp]";
    }
  }

  public record Octal() implements Operation {
    public boolean operate(StringBuilder sb) {
      if (sb.length() == 0) {
        return false;
      }
      
      // 0-7 has same decimal and octal representation
      if(sb.length() ==  1 && sb.charAt(0) >= '0' && sb.charAt(0) <= '7') {
        return false;
      }

      long val = Long.valueOf(sb.toString());
      String octalStr = Long.toOctalString(val);

      // Converting to octal would cause "overflow"; skip
      if (octalStr.length() > 4) {
        return false;
      }

      sb.replace(0, sb.length(), octalStr);
      return true;
    }

    public String toString() {
      return "[oct]";
    }
  }

  public static int getNumSigDigits(StringBuilder sb) {
    int firstSigDig = 0;
    while (firstSigDig < sb.length() && sb.charAt(firstSigDig) == '0') {
      firstSigDig++;
    }

    return sb.length() - firstSigDig;
  }
}
