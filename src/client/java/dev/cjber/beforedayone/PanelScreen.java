package dev.cjber.beforedayone;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** A screen whose rows sit in one centred vanilla panel, with the world visible around it. */
abstract class PanelScreen extends Screen {
  static final int TEXT_COLOUR = 0xe0e0e0;
  static final int BUTTON_HEIGHT = 20;
  private static final int WIDE_BUTTON_WIDTH = 200;
  private static final Identifier PANEL_TEXTURE =
      new Identifier("textures/gui/social_interactions.png");

  private final Screen parent;
  private final List<PanelLayout.Row> rows = new ArrayList<>();
  private final List<IntConsumer> placers = new ArrayList<>();
  private PanelLayout layout;

  PanelScreen(Text title, Screen parent) {
    super(title);
    this.parent = parent;
  }

  /** Adds every row below the title, from top to bottom. */
  protected abstract void addRows();

  @Override
  protected final void init() {
    rows.clear();
    placers.clear();
    textRow(0, title, 0xffffff);
    addRows();
    layout = new PanelLayout(width, height, rows);
    for (int i = 0; i < placers.size(); i++) {
      placers.get(i).accept(layout.rowY(i));
    }
  }

  /** Adds a row whose content is placed once its vertical position is known. */
  protected final void row(int gapAbove, int rowHeight, IntConsumer placer) {
    rows.add(new PanelLayout.Row(gapAbove, rowHeight));
    placers.add(placer);
  }

  protected final void textRow(int gapAbove, Text text, int colour) {
    textRow(gapAbove, textHeight(text, contentWidth()), () -> text, colour);
  }

  protected final void textRow(int gapAbove, int rowHeight, Supplier<Text> text, int colour) {
    row(
        gapAbove,
        rowHeight,
        y ->
            addDrawable((context, mouseX, mouseY, delta) -> {
              int lineY = y;
              for (OrderedText line : textRenderer.wrapLines(text.get(), contentWidth())) {
                context.drawCenteredTextWithShadow(textRenderer, line, width / 2, lineY, colour);
                lineY += textRenderer.fontHeight;
              }
            }));
  }

  /** Adds one centred button, or several buttons sharing the panel width in equal columns. */
  protected final void buttonRow(int gapAbove, ButtonWidget... buttons) {
    row(
        gapAbove,
        BUTTON_HEIGHT,
        y -> {
          int buttonWidth =
              buttons.length == 1
                  ? WIDE_BUTTON_WIDTH
                  : PanelLayout.columnWidth(contentWidth(), buttons.length);
          int step = buttonWidth + PanelLayout.COLUMN_GAP;
          int x = (width - (buttons.length * step - PanelLayout.COLUMN_GAP)) / 2;
          for (ButtonWidget button : buttons) {
            button.setPosition(x, y);
            button.setWidth(buttonWidth);
            addDrawableChild(button);
            x += step;
          }
        });
  }

  protected final void doneRow() {
    buttonRow(12, button(Text.translatable("gui.done"), this::close));
  }

  protected static ButtonWidget button(Text label, Runnable action) {
    return ButtonWidget.builder(label, b -> action.run()).build();
  }

  protected final int contentWidth() {
    return PanelLayout.contentWidth(width);
  }

  protected final int textHeight(Text text, int maxWidth) {
    return textRenderer.getWrappedLinesHeight(text, maxWidth);
  }

  /** Outlines the button for the choice in effect. */
  protected static void outline(DrawContext context, ButtonWidget button) {
    context.drawBorder(
        button.getX() - 1,
        button.getY() - 1,
        button.getWidth() + 2,
        button.getHeight() + 2,
        0xffffffff);
  }

  @Override
  public void close() {
    client.setScreen(parent);
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    if (client.world == null) {
      renderBackgroundTexture(context);
    } else {
      context.fillGradient(0, 0, width, height, 0x60101010, 0x70101010);
    }
    context.drawNineSlicedTexture(
        PANEL_TEXTURE, layout.x(), layout.y(), layout.width(), layout.height(), 8, 236, 34, 1, 1);
    super.render(context, mouseX, mouseY, delta);
  }
}
