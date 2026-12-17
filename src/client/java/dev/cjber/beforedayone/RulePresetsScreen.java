package dev.cjber.beforedayone;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class RulePresetsScreen extends Screen {
  private final Screen parent;
  private final IntegratedServer server;
  private final Map<RulePreset, ButtonWidget> presetButtons = new EnumMap<>(RulePreset.class);
  private RulePreset applied;

  RulePresetsScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.presets"));
    this.parent = parent;
    this.server = server;
  }

  @Override
  protected void init() {
    presetButtons.clear();
    int center = width / 2;
    int top = height / 2 - 64;
    int index = 0;
    for (RulePreset preset : RulePreset.values()) {
      ButtonWidget button =
          addDrawableChild(
              ButtonWidget.builder(Text.translatable(preset.translationKey()), b -> apply(preset))
                  .dimensions(center - 110, top + index * 34, 220, 20)
                  .build());
      presetButtons.put(preset, button);
      index++;
    }
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(center - 100, top + 114, 200, 20)
            .build());
  }

  private void apply(RulePreset preset) {
    applied = preset;
    server.execute(() -> RulePresets.apply(server, preset));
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
    Backdrop.render(context, width, height);
    int center = width / 2;
    int top = height / 2 - 64;
    context.drawCenteredTextWithShadow(textRenderer, title, center, top - 36, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer, Text.translatable("beforedayone.presets.hint"), center, top - 20, 0xcbded9);
    int descriptionY = top + 21;
    for (RulePreset preset : RulePreset.values()) {
      context.drawCenteredTextWithShadow(
          textRenderer, Text.translatable(preset.descriptionKey()), center, descriptionY, 0xaaaaaa);
      descriptionY += 34;
    }
    if (applied != null) {
      context.drawCenteredTextWithShadow(
          textRenderer,
          Text.translatable(
              "beforedayone.presets.applied", Text.translatable(applied.translationKey())),
          center,
          top + 102,
          0xffe080);
    }
    super.render(context, mouseX, mouseY, delta);
    ButtonWidget appliedButton = applied == null ? null : presetButtons.get(applied);
    if (appliedButton != null) {
      context.drawBorder(
          appliedButton.getX() - 1,
          appliedButton.getY() - 1,
          appliedButton.getWidth() + 2,
          appliedButton.getHeight() + 2,
          0xffffffff);
    }
  }
}
