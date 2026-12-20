package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.RulePreset;
import dev.cjber.beforedayone.RulePresets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class RulePresetsScreen extends PanelScreen {
  private static final int BUTTON_WIDTH = 144;

  private final IntegratedServer server;
  private final Map<RulePreset, Button> presetButtons = new EnumMap<>(RulePreset.class);
  private RulePreset applied;

  RulePresetsScreen(Screen parent, IntegratedServer server) {
    super(Component.translatable("beforedayone.presets"), parent);
    this.server = server;
  }

  @Override
  protected void addRows() {
    textRow(6, Component.translatable("beforedayone.presets.hint"), TEXT_COLOUR);
    int gapAbove = 12;
    for (RulePreset preset : RulePreset.values()) {
      presetRow(gapAbove, preset);
      gapAbove = 8;
    }
    doneRow();
  }

  private void presetRow(int gapAbove, RulePreset preset) {
    Component description = Component.translatable(preset.descriptionKey());
    int descriptionWidth = contentWidth() - BUTTON_WIDTH - PanelLayout.COLUMN_GAP;
    int descriptionHeight = textHeight(description, descriptionWidth);
    int rowHeight = Math.max(BUTTON_HEIGHT, descriptionHeight);
    List<FormattedCharSequence> lines = font.split(description, descriptionWidth);
    Button button = button(label(preset), () -> apply(preset));
    presetButtons.put(preset, button);
    row(
        gapAbove,
        rowHeight,
        y -> {
          int left = (width - contentWidth()) / 2;
          button.setX(left);
          button.setY(y + (rowHeight - BUTTON_HEIGHT) / 2);
          button.setWidth(BUTTON_WIDTH);
          addRenderableWidget(button);
        },
        (canvas, y) -> {
          int left = (width - contentWidth()) / 2;
          int lineY = y + (rowHeight - descriptionHeight + 1) / 2;
          for (FormattedCharSequence line : lines) {
            canvas.text(
                font, line, left + BUTTON_WIDTH + PanelLayout.COLUMN_GAP, lineY, TEXT_COLOUR);
            lineY += font.lineHeight;
          }
        });
  }

  private Component label(RulePreset preset) {
    Component name = Component.translatable(preset.translationKey());
    return preset == applied ? Component.translatable("beforedayone.presets.applied", name) : name;
  }

  private void apply(RulePreset preset) {
    applied = preset;
    server.execute(() -> RulePresets.apply(server, preset));
    presetButtons.forEach((each, button) -> button.setMessage(label(each)));
  }

  @Override
  protected void paintOverlay(UiCanvas canvas) {
    if (applied != null) {
      outline(canvas, presetButtons.get(applied));
    }
  }
}
