package day06;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import util.AOCSolution;
import util.RunnerOptions;

public class Solution implements AOCSolution {
  final int levelWithCenter;
  final int graphSize;
  final Map<String, Set<String>> graph;

  record Point(int r, int c) {
    public String toString() {
      return "(" + r + ", " + c + ")";
    }
  }

  public Solution(RunnerOptions options) {
    this.graph = new HashMap<>();
    Set<String> nodes = new HashSet<>();

    List<String> lines = options.getAOCInput().asListString();
    for (String line : lines) {
      String[] parts = line.split("-");
      String[] neighbors = parts[1].split(",");

      for (String neighbor : neighbors) {
        // Update neighbor sets
        Set<String> neighborSet = graph.get(neighbor);
        if (neighborSet == null) {
          neighborSet = new HashSet<>();
        }
        
        nodes.add(parts[0]);
        neighborSet.add(parts[0]);
        graph.put(neighbor, neighborSet);

        // Update part[0] list
        Set<String> sourceSet = graph.get(parts[0]);
        if (sourceSet == null) {
          sourceSet = new HashSet<>();
        }

        nodes.add(neighbor);
        sourceSet.add(neighbor);
        graph.put(parts[0], sourceSet);
      }
    }

    this.graphSize = nodes.size();
    this.levelWithCenter = (2 * (int) Math.sqrt(this.graphSize) - 1) / 2;
    
    System.out.println(graph);
    System.out.println(graphSize);
  }

  public List<String> getCorners() {
    List<String> corners = new ArrayList<>(4);
    for (String node : graph.keySet()) {
      if (graph.get(node).size() == 2) {
        corners.add(node);
      }
    }
    return corners;
  }

  /*
    Observations
    - A center node is only possible if the graph has an odd number of nodes
    - For a graph of n nodes, the "grid" has sqrt(n) rows and cols
    - Node types
      - A "corner" is any node that only has 2 neighbors
      - An "edge" node has exactly 3 neighbors
      - An "internal" node has exactly 4 neighbors.
    - We can only infer a 0D topology from the input for this graph.
      - e.g., imagine building the graph and stacking every point on top of each other, then looking from the top down
    - We can get a 1D linear topology by BFS-ing from a source node
      - e.g. imagine "stacks" forming a chain, where each "stack" is a set of nodes with the same Chebyshev distance from the source
      - BFS-ing can give many different valid topologies, so it alone is not sufficient to find an exact middle
      - Each "stack" contains at most sqrt(n) nodes
        - Example 3x3 toposort from top-left corner node, with nodes in each stack
                o --> o --> o --> o --> o
                1     2     3     6     9
                      4     5     8
                            7
    - Knowing the center usually requires knowing the full 2D topology
      - I.e. being able to reason about the layout of all nodes relative to each other
      - However, observe that in any BFS originating from a corner as the source, the center node always lands in the "middle stack"
        - For the above 3x3 grid, the center node is "5"
        - Another example 3x3 Chebyshev chain resulting from a BFS sourced at the bottom-left corner node
                o --> o --> o --> o --> o
                7     4     1     2     3
                      8     5     6
                            9
        - I reason that the center node is the only node these middle stacks can have in common, since they cover different diagonals.
    - How do we know when we've hit the "middle level" wehen BFS-ing?
      - Recall that for grid size n, side length is sqrt(n)
      - A BFS starting from a corner has (2 * sqrt(n) - 1) levels
      - The middle level of a BFS starting from a corner is therefore floor((2 * sqrt(n) - 1) / 2)
    - It follows due to the above, how we can find the center:
      - Remembering that we have no way of differentiating which corner is which, only that it *is* a corner
      - Perform a bfs from all corners, tracking the center row of nodes found from each
      - Iterate over all center rows from all 4 corner searches, counting node appearances
      - The center is the node that appears in every middle row (i.e. has count=4), and it is the only node that can do so.
  */
  public String part1() {
    HashMap<String, Integer> appearances = new HashMap<>(this.graphSize);
    for (String corner : getCorners()) {
      List<String> middleLevel = getMiddleLevel(corner);

      for (String middleNode : middleLevel) {
        Integer count = appearances.get(middleNode);
        if (count == null) {
          appearances.put(middleNode, 1);
        } else {
          appearances.put(middleNode, count + 1);
        }
      }
    }

    for (String key : appearances.keySet()) {
      if (appearances.get(key) == 4) {
        return key;
      }
    }

    return "-1";
  }

  public String part2() {
    return "";
  }

  private List<String> getMiddleLevel(String start) {
    List<String> result = new ArrayList<>();
    Deque<String> q = new ArrayDeque<>(this.graphSize);
    HashSet<String> seen = new HashSet<String>(this.graphSize);
    q.offer(start);
    
    int level = 0;
    while (!q.isEmpty() && level <= levelWithCenter) {
      for (int a = q.size(); a > 0; a--) {
        String next = q.poll();
        if (seen.contains(next)) {
          continue;
        }

        seen.add(next);

        if (level == levelWithCenter) {
          result.add(next);
        }

        for (String neighbor : this.graph.get(next)) {
          if (!seen.contains(neighbor)) {
            q.offer(neighbor);
          }
        }
      }

      level++;
    }

    return result;
  }
}
