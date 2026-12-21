package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.Ids;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Drawing calls shared by the old GuiGraphics and 26.4's GuiGraphicsExtractor. */
//? if >=26.4.1 {
/*final class UiCanvas {
  private final net.minecraft.client.gui.GuiGraphicsExtractor graphics;

  UiCanvas(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
    this.graphics = graphics;
  }

  int mouseX() {
    return graphics.mouseX();
  }

  int mouseY() {
    return graphics.mouseY();
  }

  void fill(int x1, int y1, int x2, int y2, int color) {
    graphics.fill(x1, y1, x2, y2, color);
  }

  void centeredText(Font font, Component text, int x, int y, int color) {
    graphics.centeredText(font, text, x, y, color);
  }

  void centeredText(Font font, FormattedCharSequence text, int x, int y, int color) {
    graphics.centeredText(font, text, x, y, color);
  }

  void text(Font font, FormattedCharSequence text, int x, int y, int color) {
    graphics.text(font, text, x, y, color, true);
  }

  void outline(int x, int y, int width, int height, int color) {
    graphics.outline(x, y, width, height, color);
  }

  void nineSliced(
      ResourceLocation texture,
      int x,
      int y,
      int width,
      int height,
      int slice,
      int textureWidth,
      int textureHeight,
      int u,
      int v) {
    // A flat panel stands in for the atlas texture on the extractor GUI.
    graphics.fill(x, y, x + width, y + height, 0xFF202020);
    graphics.outline(x, y, width, height, 0xFF777777);
  }

  void texture(
      ResourceLocation texture,
      int x,
      int y,
      int u,
      int v,
      int width,
      int height,
      int textureWidth,
      int textureHeight) {
    graphics.blit(
        net.minecraft.client.gui.GuiPipeline.TEXTURED,
        texture,
        x,
        y,
        (float) u,
        (float) v,
        width,
        height,
        width,
        height,
        textureWidth,
        textureHeight,
        -1);
  }

  void item(ItemStack stack, int x, int y) {
    graphics.item(stack, x, y);
  }

  void itemDecorations(Font font, ItemStack stack, int x, int y) {
    graphics.itemDecorations(font, stack, x, y);
  }

  void itemTooltip(Font font, ItemStack stack, int x, int y) {
    graphics.setTooltipForNextFrame(font, stack, x, y);
  }
}
*///?} else {
final class UiCanvas {
  private final net.minecraft.client.gui.GuiGraphics graphics;
  private final int mouseX;
  private final int mouseY;

  UiCanvas(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY) {
    this.graphics = graphics;
    this.mouseX = mouseX;
    this.mouseY = mouseY;
  }

  int mouseX() {
    return mouseX;
  }

  int mouseY() {
    return mouseY;
  }

  void fill(int x1, int y1, int x2, int y2, int color) {
    graphics.fill(x1, y1, x2, y2, color);
  }

  void centeredText(Font font, Component text, int x, int y, int color) {
    graphics.drawCenteredString(font, text, x, y, color);
  }

  void centeredText(Font font, FormattedCharSequence text, int x, int y, int color) {
    graphics.drawCenteredString(font, text, x, y, color);
  }

  void text(Font font, FormattedCharSequence text, int x, int y, int color) {
    graphics.drawString(font, text, x, y, color, true);
  }

  void outline(int x, int y, int width, int height, int color) {
    graphics.renderOutline(x, y, width, height, color);
  }

  void nineSliced(
      ResourceLocation texture,
      int x,
      int y,
      int width,
      int height,
      int slice,
      int textureWidth,
      int textureHeight,
      int u,
      int v) {
    //? if >=1.21 {
    graphics.fill(x, y, x + width, y + height, 0xFF202020);
    graphics.renderOutline(x, y, width, height, 0xFF777777);
    //?} else {
    /*graphics.blitNineSliced(texture, x, y, width, height, slice, textureWidth, textureHeight, u, v);
    *///?}
  }

  void texture(
      ResourceLocation texture,
      int x,
      int y,
      int u,
      int v,
      int width,
      int height,
      int textureWidth,
      int textureHeight) {
    //? if >=1.21.11 {
    /*graphics.blit(
        texture,
        x,
        y,
        x + width,
        y + height,
        (float) u / textureWidth,
        (float) (u + width) / textureWidth,
        (float) v / textureHeight,
        (float) (v + height) / textureHeight);
    *///?} else {
    graphics.blit(
        texture,
        x,
        y,
        width,
        height,
        (float) u,
        (float) v,
        width,
        height,
        textureWidth,
        textureHeight);
    //?}
  }

  void item(ItemStack stack, int x, int y) {
    graphics.renderItem(stack, x, y);
  }

  void itemDecorations(Font font, ItemStack stack, int x, int y) {
    graphics.renderItemDecorations(font, stack, x, y);
  }

  void itemTooltip(Font font, ItemStack stack, int x, int y) {
    //? if >=1.21.11 {
    /*graphics.setTooltipForNextFrame(font, stack, x, y);
    *///?} else {
    graphics.renderTooltip(font, stack, x, y);
    //?}
  }
}
//?}
