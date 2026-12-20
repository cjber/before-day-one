package dev.cjber.beforedayone.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

final class PanelLayoutTest {
  private static final List<PanelLayout.Row> ROWS =
      List.of(new PanelLayout.Row(0, 9), new PanelLayout.Row(12, 20), new PanelLayout.Row(4, 20));

  @Test
  void centresThePanelAndKeepsEvenPadding() {
    PanelLayout layout = new PanelLayout(533, 300, ROWS);
    assertEquals(340, layout.width());
    assertEquals(16 + 9 + 12 + 20 + 4 + 20 + 16, layout.height());
    assertEquals((533 - 340) / 2, layout.x());
    assertEquals((300 - layout.height()) / 2, layout.y());
    assertEquals(layout.y() + 16, layout.rowY(0));
    assertEquals(layout.rowY(0) + 9 + 12, layout.rowY(1));
    assertEquals(layout.y() + layout.height() - 16, layout.rowY(2) + 20);
  }

  @Test
  void staysInsideTheSmallestGui() {
    PanelLayout layout = new PanelLayout(320, 240, ROWS);
    assertEquals(4, layout.x());
    assertEquals(312, layout.width());
  }

  @Test
  void aPanelTallerThanTheScreenKeepsItsTitleVisible() {
    PanelLayout layout = new PanelLayout(320, 240, List.of(new PanelLayout.Row(0, 300)));
    assertEquals(0, layout.y());
  }

  @Test
  void columnsShareTheWidthWithoutOverlapping() {
    for (int screenWidth = 320; screenWidth <= 1920; screenWidth++) {
      int content = PanelLayout.contentWidth(screenWidth);
      int column = PanelLayout.columnWidth(content, 2);
      assertTrue(column >= 130);
      assertTrue(2 * column + PanelLayout.COLUMN_GAP <= content);
    }
  }
}
