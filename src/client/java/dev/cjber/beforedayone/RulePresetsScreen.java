package dev.cjber.beforedayone;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

final class RulePresetsScreen extends PanelScreen {
  private static final int BUTTON_WIDTH = 144;

  private final IntegratedServer server;
  private final Map<RulePreset, ButtonWidget> presetButtons = new EnumMap<>(RulePreset.class);
  private RulePreset applied;

  RulePresetsScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.presets"), parent);
    this.server = server;
  }

  @Override
  protected void addRows() {
    textRow(6, Text.translatable("beforedayone.presets.hint"), TEXT_COLOUR);
    int gapAbove = 12;
    for (RulePreset preset : RulePreset.values()) {
      presetRow(gapAbove, preset);
      gapAbove = 8;
    }
    doneRow();
  }

  /** Puts the preset's button on the left and what it changes beside it. */
  private void presetRow(int gapAbove, RulePreset preset) {
    Text description = Text.translatable(preset.descriptionKey());
    int descriptionWidth = contentWidth() - BUTTON_WIDTH - PanelLayout.COLUMN_GAP;
    int descriptionHeight = textHeight(description, descriptionWidth);
    int rowHeight = Math.max(BUTTON_HEIGHT, descriptionHeight);
    List<OrderedText> lines = textRenderer.wrapLines(description, descriptionWidth);
    ButtonWidget button = button(label(preset), () -> apply(preset));
    presetButtons.put(preset, button);
    row(
        gapAbove,
        rowHeight,
        y -> {
          int left = (width - contentWidth()) / 2;
          button.setPosition(left, y + (rowHeight - BUTTON_HEIGHT) / 2);
          button.setWidth(BUTTON_WIDTH);
          addDrawableChild(button);
          addDrawable((context, mouseX, mouseY, delta) -> {
            int lineY = y + (rowHeight - descriptionHeight + 1) / 2;
            for (OrderedText line : lines) {
              context.drawTextWithShadow(
                  textRenderer,
                  line,
                  left + BUTTON_WIDTH + PanelLayout.COLUMN_GAP,
                  lineY,
                  TEXT_COLOUR);
              lineY += textRenderer.fontHeight;
            }
          });
        });
  }

  private Text label(RulePreset preset) {
    Text name = Text.translatable(preset.translationKey());
    return preset == applied ? Text.translatable("beforedayone.presets.applied", name) : name;
  }

  private void apply(RulePreset preset) {
    applied = preset;
    server.execute(() -> RulePresets.apply(server, preset));
    presetButtons.forEach((each, button) -> button.setMessage(label(each)));
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    super.render(context, mouseX, mouseY, delta);
    if (applied != null) {
      outline(context, presetButtons.get(applied));
    }
  }
}
