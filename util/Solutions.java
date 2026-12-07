package util;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import day01.BucketSolution;
import day01.HeapSolution;

public final class Solutions {
  public record Variant(String name, Function<RunnerOptions, AOCSolution> constructor) {
    public AOCSolution create(RunnerOptions input) {
      return constructor.apply(input);
    }
  }

  private static final Map<String, List<Variant>> REGISTRY = Map.of(
    "day01", List.of(
      new Variant("heap", HeapSolution::new),
      new Variant("bucket", BucketSolution::new)
    ),
    "day02", List.of(
      new Variant("default", day02.Solution::new)
    ),
    "day03", List.of(
      new Variant("pivot", day03.Pivot::new),
      new Variant("brute", day03.BruteForce::new)
    ),
    "day04", List.of(
      new Variant("part1", day04.Part1::new),
      new Variant("part2", day04.Part2::new)
    ),
    "day05", List.of(
      new Variant("default", day05.Solution::new)
    ),
    "day06", List.of(
      new Variant("default", day06.Solution::new)
    )
  );

  private Solutions() {}

  public static List<Variant> variants(String day, List<String> requestedNames) {
    List<Variant> registered = REGISTRY.get(day);
    if (registered == null) {
      throw new IllegalArgumentException("No solution registered for: " + day);
    }
    if (requestedNames.isEmpty()) {
      return registered;
    }
    return requestedNames.stream()
      .map(name -> find(day, registered, name))
      .toList();
  }

  private static Variant find(String day, List<Variant> registered, String name) {
    return registered.stream()
      .filter(variant -> variant.name().equals(name))
      .findFirst()
      .orElseThrow(() -> new IllegalArgumentException(
        "No solution named " + name + " for " + day + ". Available: " + names(registered)
      ));
  }

  private static String names(List<Variant> variants) {
    return String.join(", ", variants.stream().map(Variant::name).toList());
  }
}
