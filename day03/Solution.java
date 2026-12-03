package day03;

import java.util.Arrays;

import util.AOCInput;
import util.AOCSolution;

public class Solution implements AOCSolution {
  public static final int TOP_K = 3;

  final char[][] grid;
  final int rows;
  final int cols;

  public Solution(AOCInput input) {
    this.grid = input.asCharGrid();
    this.rows = this.grid.length;
    this.cols = this.grid[0].length;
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
    for (int r1 = 0; r1 < rows; r1++) {
      for (int c1 = 0; c1 < cols; c1++) {
        int r2 = r1 + 1;
        int c2 = c1 + 1;
        while (r2 < rows && c2 < cols) {
          for (int i = 0; i < r2 - r1; i++) {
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

    return String.valueOf(squareCount);
  }

  private boolean isStrictSquare(int r1, int c1, int r2, int c2) {
    return grid[r1][c1] == '#'
      && grid[r2][c2] == '#'
      && grid[r1][c2] == '#'
      && grid[r2][c1] == '#';
  }

  private boolean isRotatedSquare(int r1, int c1, int r2, int c2, int[] offsets) {
    return grid[r1][c1 + offsets[0]] == '#'
      && grid[r1 + offsets[1]][c2] == '#'
      && grid[r2][c2 - offsets[2]] == '#'
      && grid[r2 - offsets[3]][c1] == '#';
  }
}