package day03;

import java.util.Arrays;

import util.RunnerOptions;

public class Pivot extends BruteForce {
  final static int[][] JUMP_MATRIX = new int[][]{{0, 1}, {1, 1}, {1, 0}};
  final static int[][] TURN_MATRIX = new int[][]{{1,-1}, {0, -2}, {-1,-1}};

  public Pivot(RunnerOptions options) {
    super(options);
  }

  /*
  For a point (r,c), instead of checking all squares around the edge as in BruteForce,
  Check only the possible squares that can contain (r,c). This allows us to skip periods
  as we iterate the grid.

  Squares of size 2:
  ...@@...
  ...@@...
  ........
  ........
  ........
  ........
  offset
  (1,0)

  Squares of size 3:
  ...*.@..   ...*....
  ........   ..@.@...
  ...@.@..   ...@....
  ........   ........
  ........   ........
  ........   ........
  offset     offset
  (2,0)      (1,1)

  Squares of size 4:
  ...*..@.   ...*....   ...*....
  ........   .....@..   .@......
  ........   ..@.....   ....@...
  ...@..@.   ....@...   ..@.....
  ........   ........   ........
  offset     offset     offset
  (3,0)      (2,1)      (1,2)

  Squares of size 5:
  ...*...@   ...*....   ...*....  ...*....
  ........   ......@.   ........  @.......
  ........   ........   .@...@..  ........
  ........   ..@.....   ........  ....@...
  ...@...@   .....@..   ...@....  .@......
  offset    offset      offset    offset
  (4,0)     (3,1)       (2,2)     (1,3)

  .....*.. -->  .....*..
  ........      ........
  ........      ...@...@
  ........      ........
  .....@..      .....@..

  Squares of size n: (n-1)
    - From starting point (r,c) "*", check all @ positions by "turning"
    - If a "turn" goes out of bounds, continue
    - If a "turn" is not a '#', continue
    - increment count if we are able to turn 3 times
    - expand radius until we encounter a point that is out of bounds (oob). All
    radii past that point will also be oob - break the loop and continue iterating.
  */
  public String part2() {
    int squareCount = 0;
    int whileLoops = 0;
    int totalPossibleSquaresChecked = 0;

    // Skip the last row and column, where it is impossible for
    // squares to occur.
    for (int row = 0; row < rows - 1; row++) {
      for (int col = 0; col < cols - 1; col++) {
        if (grid[row][col] == '.') {
          continue;
        }

        // Initial scale is always 1
        int scale = 1;

        // Initial rotation is # of times we need to rotate until rotated square fits in bounds
        int rotation = Math.max(0, col + scale - cols + 1);

        // Maximum times we can rotate until bottom left goes out of bounds
        int maxRotations = Math.min(scale - 1, col);
        while (true) {
          whileLoops++;

          boolean allTrees = true;
          for (int j = 0; j < JUMP_MATRIX.length; j++) {
            int r1 = row + JUMP_MATRIX[j][0] * scale + TURN_MATRIX[j][0] * rotation;
            int c1 = col + JUMP_MATRIX[j][1] * scale + TURN_MATRIX[j][1] * rotation;
            totalPossibleSquaresChecked++;

            // Short-circuit iterating around the square as soon as we find a non-tree
            if (grid[r1][c1] == '.') {
              allTrees = false;
              break;
            }
          }

          // If all jumps landed on trees, wouldn't you believe it, we found a square.
          if (allTrees) {
            squareCount++;
          }

          if (debugLevel > 1) {
            System.out.println("*("+row+", "+col+") "+scale+" - "+rotation+" - " + maxRotations);
            debugJumpMatrix(row, col, scale, rotation);
          }

          // If we haven't rotated all the way yet, keep going
          if (++rotation <= maxRotations) {
            continue;
          }

          // Otherwise, when we can't rotate anymore at this scale, scale up & reset rotation
          scale++;
          rotation = Math.max(0, col + scale - cols + 1);
          maxRotations = Math.min(scale - 1, col);

          // If our new scale exceeds the remaining unchecked height of the grid, all squares past
          // that point will always be out of bounds no matter the rotation, so we are done checking.
          if ((row + scale) >= rows) {
            break;
          }
        }
      }
    }

    if (debugLevel >= 1) {
      System.out.println("==== pivot ====");
      System.out.println("total cells: " + rows*cols);
      System.out.println("totalWhileLoops: " + whileLoops);
      System.out.println("totalPossibleSquaresChecked: " + totalPossibleSquaresChecked);
    }

    return String.valueOf(squareCount);
  }

  private void debugJumpMatrix(int r, int c, int scale, int rotation) {
    char[][] grid2 = new char[rows][cols];
    for (int r2 = 0; r2 < grid.length; r2++) {
      for (int c2 = 0; c2 < grid[r2].length; c2++) {
        grid2[r2][c2] = grid[r2][c2];
      }
    }

    grid2[r][c] = '*';
    for (int j = 0; j < JUMP_MATRIX.length; j++) {
      int jr = r + JUMP_MATRIX[j][0] * scale + TURN_MATRIX[j][0] * rotation;
      int jc = c + JUMP_MATRIX[j][1] * scale + TURN_MATRIX[j][1] * rotation;
      if (jr < 0 || jc < 0 || jr >= rows || jc >= cols) {
        continue;
      }

      if (grid2[jr][jc] == '#') {
        grid2[jr][jc] = '@';
      } else {
        grid2[jr][jc] = 'X';
      }
    }

    for (char[] row : grid2) {
      System.out.println(Arrays.toString(row));
    }
    System.out.println();
  }
}