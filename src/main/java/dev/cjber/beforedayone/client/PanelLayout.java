package dev.cjber.beforedayone.client;

import java.util.List;

/**
 * Stacks rows from top to bottom in a panel centred on the screen. Kept free of Minecraft types so
 * JUnit covers it.
 */
final class PanelLayout {
  static final int PADDING = 16;
  static final int COLUMN_GAP = 8;
  private static final int MAX_CONTENT_WIDTH = 308;
  private static final int SCREEN_MARGIN = 4;

  /** The space above a row is ignored for the first row, which starts at the panel padding. */
  record Row(int gapAbove, int height) {}

  private final int[] rowY;
  private final int x;
  private final int y;
  private final int width;
  private final int height;

  PanelLayout(int screenWidth, int screenHeight, List<Row> rows) {
    rowY = new int[rows.size()];
    int offset = PADDING;
    for (int i = 0; i < rowY.length; i++) {
      offset += i == 0 ? 0 : rows.get(i).gapAbove();
      rowY[i] = offset;
      offset += rows.get(i).height();
    }
    width = contentWidth(screenWidth) + 2 * PADDING;
    height = offset + PADDING;
    x = (screenWidth - width) / 2;
    y = Math.max(0, (screenHeight - height) / 2);
  }

  static int contentWidth(int screenWidth) {
    return Math.min(MAX_CONTENT_WIDTH, screenWidth - 2 * (SCREEN_MARGIN + PADDING));
  }

  static int columnWidth(int contentWidth, int columns) {
    return (contentWidth - (columns - 1) * COLUMN_GAP) / columns;
  }

  int x() {
    return x;
  }

  int y() {
    return y;
  }

  int width() {
    return width;
  }

  int height() {
    return height;
  }

  int rowY(int row) {
    return y + rowY[row];
  }
}
