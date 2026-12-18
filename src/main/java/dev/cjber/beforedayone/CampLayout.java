package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;

/** Where the pieces of a starting camp sit around the player, in blocks east and south. */
public final class CampLayout {
  public record Offset(int east, int south) {}

  /** Spots two blocks out in each direction, then wider rings for uneven ground. */
  private static final List<Offset> RING =
      List.of(
          new Offset(2, 0),
          new Offset(0, 2),
          new Offset(-2, 0),
          new Offset(0, -2),
          new Offset(3, 2),
          new Offset(-2, 3),
          new Offset(-3, -2),
          new Offset(2, -3),
          new Offset(4, 0),
          new Offset(0, 4),
          new Offset(-4, 0),
          new Offset(0, -4));

  private CampLayout() {}

  /** The spots to try for the nth piece: its own side first, then the rest, each once. */
  public static List<Offset> candidates(int piece) {
    List<Offset> ordered = new ArrayList<>();
    for (int i = 0; i < RING.size(); i++) {
      ordered.add(RING.get((i + piece) % RING.size()));
    }
    return ordered;
  }
}
