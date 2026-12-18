package dev.cjber.beforedayone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

class CampLayoutTest {
  @Test
  void everyPieceTriesEverySpotOnce() {
    for (int piece = 0; piece < 3; piece++) {
      var spots = CampLayout.candidates(piece);
      assertEquals(spots.size(), new HashSet<>(spots).size());
      assertEquals(CampLayout.candidates(0).size(), spots.size());
    }
  }

  @Test
  void piecesPreferDifferentSides() {
    assertNotEquals(CampLayout.candidates(0).get(0), CampLayout.candidates(1).get(0));
    assertNotEquals(CampLayout.candidates(1).get(0), CampLayout.candidates(2).get(0));
  }

  @Test
  void nearestSpotsAreOnlyTwoBlocksFromThePlayer() {
    for (int piece = 0; piece < 3; piece++) {
      var first = CampLayout.candidates(piece).get(0);
      assertEquals(2, Math.abs(first.east()) + Math.abs(first.south()));
    }
  }
}
