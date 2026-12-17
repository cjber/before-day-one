package dev.cjber.beforedayone;

import net.minecraft.client.gui.DrawContext;

final class Backdrop {
  private Backdrop() {}

  static void render(DrawContext context, int width, int height) {
    context.fillGradient(0, 0, width, height, 0x78101010, 0x88101010);
  }
}
