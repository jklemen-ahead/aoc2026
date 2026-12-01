package util;

import java.util.Map;
import java.util.function.Function;

import day01.Solution;

public final class Solutions {
  private static final Map<String, Function<AOCInput, AOCSolution>> REGISTRY = Map.of(
    "day01", Solution::new
  );

  private Solutions() {}

  public static AOCSolution create(String name, AOCInput input) {
    Function<AOCInput, AOCSolution> constructor = REGISTRY.get(name);
    if (constructor == null) {
      throw new IllegalArgumentException("No solution registered for: " + name);
    }
    return constructor.apply(input);
  }
}
