package day03;

import util.RunnerOptions;
import util.AOCSolution;

public class BruteForce implements AOCSolution {
  final char[][] grid;
  final int rows;
  final int cols;
  final int debugLevel;

  public BruteForce(RunnerOptions options) {
    this.grid = options.getAOCInput().asCharGrid();
    this.rows = this.grid.length;
    this.cols = this.grid[0].length;
    this.debugLevel = options.debugLevel();
  }

  public String part1() {
    int squareCount = 0;
    for (int r1 = 0; r1 < rows; r1++) {
      for (int c1 = 0; c1 < cols; c1++) {
        if (grid[r1][c1] != '#') {
          continue;
        }
        
        int r2 = r1 + 1;
        int c2 = c1 + 1;
        while (r2 < rows && c2 < cols) {
          if (isStrictSquare(r1, c1, r2++, c2++)) {
            squareCount++;
          }
        }
      }
    }

    return String.valueOf(squareCount);
  }

  /*
  Squares of size 2:
  @@
  @@

  Squares of size 3:
  @.@   .@.
  ...   @.@
  @.@   .@.

  Squares of size 4:
  @..@  .@..  ..@.  
  ....  ...@  @...
  ....  @...  ...@
  @..@  ..@.  .@..

  Squares of size n: (n-1)
  */
  public String part2() {
    int[] offsets = new int[4];
    int squareCount = 0;
    int totalPossibleSquaresChecked = 0;
    for (int r1 = 0; r1 < rows; r1++) {
      for (int c1 = 0; c1 < cols; c1++) {
        int r2 = r1 + 1;
        int c2 = c1 + 1;
        while (r2 < rows && c2 < cols) {
          for (int i = 0; i < r2 - r1; i++) {
            totalPossibleSquaresChecked++;

            if (isRotatedSquare(r1, c1, r2, c2, offsets)) {
              squareCount++;
            }

            for (int o = 0; o < offsets.length; o++) {
              offsets[o]++;
            }
          }

          for (int o = 0; o < offsets.length; o++) {
            offsets[o] = 0;
          }
          r2++;
          c2++;
        }
      }
    }

    if (debugLevel > 0) {
      System.out.println("(brute) totalPossibleSquaresChecked: " + totalPossibleSquaresChecked);
    }

    return String.valueOf(squareCount);
  }

  boolean isStrictSquare(int r1, int c1, int r2, int c2) {
    return grid[r1][c1] == '#'
      && grid[r2][c2] == '#'
      && grid[r1][c2] == '#'
      && grid[r2][c1] == '#';
  }
  
  boolean isRotatedSquare(int r1, int c1, int r2, int c2, int[] offsets) {
    return grid[r1][c1 + offsets[0]] == '#'
      && grid[r1 + offsets[1]][c2] == '#'
      && grid[r2][c2 - offsets[2]] == '#'
      && grid[r2 - offsets[3]][c1] == '#';
  }
}