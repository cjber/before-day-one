package dev.cjber.beforedayone.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A screen whose rows sit in one centred panel, with the world visible around it. */
abstract class PanelScreen extends Screen {
  static final int TEXT_COLOUR = 0xFFE0E0E0;
  static final int BUTTON_HEIGHT = 20;
  private static final int WIDE_BUTTON_WIDTH = 200;
  private final Screen parent;
  private final List<PanelLayout.Row> rows = new ArrayList<>();
  private final List<IntConsumer> placers = new ArrayList<>();
  private final List<RowPainter> painters = new ArrayList<>();
  private PanelLayout layout;

  PanelScreen(Component title, Screen parent) {
    super(title);
    this.parent = parent;
  }

  protected abstract void addRows();

  @Override
  protected final void init() {
    rows.clear();
    placers.clear();
    painters.clear();
    textRow(0, title, 0xFFFFFFFF);
    addRows();
    layout = new PanelLayout(width, height, rows);
    for (int i = 0; i < placers.size(); i++) {
      placers.get(i).accept(layout.rowY(i));
    }
  }

  @FunctionalInterface
  interface RowPainter {
    void paint(UiCanvas canvas, int y);
  }

  /** Adds a row whose content is placed once its vertical position is known. */
  protected final void row(int gapAbove, int rowHeight, IntConsumer placer) {
    row(gapAbove, rowHeight, placer, null);
  }

  protected final void row(
      int gapAbove, int rowHeight, IntConsumer placer, RowPainter painter) {
    rows.add(new PanelLayout.Row(gapAbove, rowHeight));
    placers.add(placer);
    painters.add(painter);
  }

  protected final void textRow(int gapAbove, Component text, int colour) {
    textRow(gapAbove, textHeight(text, contentWidth()), () -> text, colour);
  }

  protected final void textRow(int gapAbove, int rowHeight, Supplier<Component> text, int colour) {
    row(
        gapAbove,
        rowHeight,
        y -> {},
        (canvas, y) -> {
          int lineY = y;
          for (FormattedCharSequence line : font.split(text.get(), contentWidth())) {
            canvas.centeredText(font, line, width / 2, lineY, colour);
            lineY += font.lineHeight;
          }
        });
  }

  /** Adds one centred button, or several buttons sharing the panel width in equal columns. */
  protected final void buttonRow(int gapAbove, Button... buttons) {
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
          for (Button button : buttons) {
            button.setX(x);
            button.setY(y);
            button.setWidth(buttonWidth);
            addRenderableWidget(button);
            x += step;
          }
        });
  }

  protected final void doneRow() {
    buttonRow(12, button(Component.translatable("gui.done"), this::onClose));
  }

  protected static Button button(Component label, Runnable action) {
    return Button.builder(label, b -> action.run()).bounds(0, 0, WIDE_BUTTON_WIDTH, BUTTON_HEIGHT).build();
  }

  protected final int contentWidth() {
    return PanelLayout.contentWidth(width);
  }

  protected final int textHeight(Component text, int maxWidth) {
    return font.split(text, maxWidth).size() * font.lineHeight;
  }

  /** Outlines the button for the choice in effect. */
  protected static void outline(UiCanvas canvas, Button button) {
    canvas.outline(
        button.getX() - 1,
        button.getY() - 1,
        button.getWidth() + 2,
        button.getHeight() + 2,
        0xffffffff);
  }

  @Override
  public void onClose() {
    ClientCompat.setScreen(minecraft, parent);
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  protected void paintOverlay(UiCanvas canvas) {}

  //? if >=26.4.1 {
  /*@Override
  public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
    UiCanvas canvas = new UiCanvas(graphics);
    if (minecraft.level == null) {
      extractBackground(graphics);
    } else {
      canvas.fill(0, 0, width, height, 0x40101010);
    }
    canvas.nineSliced(
        PANEL_TEXTURE, layout.x(), layout.y(), layout.width(), layout.height(), 8, 236, 34, 1, 1);
    super.extractRenderState(graphics);
    for (int i = 0; i < rows.size(); i++) {
      RowPainter painter = painters.get(i);
      if (painter != null) {
        painter.paint(canvas, layout.rowY(i));
      }
    }
    paintOverlay(canvas);
  }
  *///?} else {
  private static final net.minecraft.resources.ResourceLocation PANEL_TEXTURE =
      dev.cjber.beforedayone.Ids.of("minecraft", "textures/gui/social_interactions.png");

  @Override
  public void render(
      net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    UiCanvas canvas = new UiCanvas(graphics, mouseX, mouseY);
    if (minecraft.level == null) {
      //? if <1.21 {
      /*renderBackground(graphics);
      *///?} else {
      renderBackground(graphics, mouseX, mouseY, delta);
      //?}
    } else {
      canvas.fill(0, 0, width, height, 0x40101010);
    }
    canvas.nineSliced(
        PANEL_TEXTURE, layout.x(), layout.y(), layout.width(), layout.height(), 8, 236, 34, 1, 1);
    super.render(graphics, mouseX, mouseY, delta);
    for (int i = 0; i < rows.size(); i++) {
      RowPainter painter = painters.get(i);
      if (painter != null) {
        painter.paint(canvas, layout.rowY(i));
      }
    }
    paintOverlay(canvas);
  }
  //?}

  //? if >=26.4.1 {
  /*private static final net.minecraft.resources.Identifier PANEL_TEXTURE =
      dev.cjber.beforedayone.Ids.of("minecraft", "textures/gui/social_interactions.png");
  *///?}
}
