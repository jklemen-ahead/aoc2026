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
    int hitStopRotation = 0;
    int totalPossibleSquaresChecked = 0;
    for (int r = 0; r < rows - 1; r++) {
      for (int c = 0; c < cols - 1; c++) {
        if (grid[r][c] == '.') {
          continue;
        }

        boolean stopRotating = false;
        int scale = 1;
        // Default the rotation to what will fit inside the bounds
        int rotation = Math.max(0, c + scale - cols + 1);
        while (true) {
          // Skip matrices larger than remaining rows
          if ((r + scale) >= rows) {
            break;
          }

          // Prevent over-rotating; scale & reset rotation;
          if (stopRotating || rotation >= scale) {
            scale++;
            rotation = Math.max(0, c + scale - cols + 1);
            stopRotating = false;
            continue;
          }

          boolean allTrees = true;
          for (int j = JUMP_MATRIX.length - 1; j > -1; j--) {
            int r1 = r + JUMP_MATRIX[j][0] * scale + TURN_MATRIX[j][0] * rotation;
            int c1 = c + JUMP_MATRIX[j][1] * scale + TURN_MATRIX[j][1] * rotation;
            totalPossibleSquaresChecked++;

            if (r1 < 0 || c1 < 0 || r1 >= rows || c1 >= cols) {
              allTrees = false;

              // All rotations past this point would also be oob
              if (j == JUMP_MATRIX.length - 1) {
                stopRotating = true;
                hitStopRotation++;
                break;
              }

              continue;
            }

            if (grid[r1][c1] == '.') {
              allTrees = false;
              break;
            }
          }

          if (allTrees) {
            squareCount++;
          }

          if (debugLevel > 1) {
            System.out.println("*("+r+", "+c+") "+scale+" - "+rotation);
            debugJumpMatrix(r, c, scale, rotation, stopRotating);
          }

          rotation++;
        }
      }
    }

    if (debugLevel >= 1) {
      System.out.println("==== pivot ====");
      System.out.println("total cells: " + rows*cols);
      System.out.println("hitStopRotation: " + hitStopRotation);
      System.out.println("totalPossibleSquaresChecked: " + totalPossibleSquaresChecked);
    }

    return String.valueOf(squareCount);
  }

  private void debugJumpMatrix(int r, int c, int scale, int rotation, boolean stopRotating) {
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

      if (stopRotating) {
        grid2[jr][jc] = '!';
      } else if (grid2[jr][jc] == '#') {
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