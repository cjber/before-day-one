package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.ModConfig;
import dev.cjber.beforedayone.ModConfigFile;
import dev.cjber.beforedayone.Platform;
import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ConfigScreen extends PanelScreen {
  private final Path path;
  private ModConfig config;

  ConfigScreen(Screen parent) {
    super(Component.translatable("beforedayone.config.title"), parent);
    this.path = Platform.get().configDir().resolve(ModConfigFile.FILE_NAME);
    this.config = ModConfigFile.load(path);
  }

  @Override
  protected void addRows() {
    textRow(6, Component.translatable("beforedayone.config.hint"), TEXT_COLOUR);
    settingRow(
        12,
        "beforedayone.config.prepare",
        () -> config.prepareNewWorlds() ? "beforedayone.config.on" : "beforedayone.config.off",
        c ->
            new ModConfig(
                !c.prepareNewWorlds(),
                c.startTime(),
                c.weather(),
                c.starterKit(),
                c.startingCamp()));
    settingRow(
        4,
        "beforedayone.config.time",
        () -> config.startTime().translationKey(),
        c ->
            new ModConfig(
                c.prepareNewWorlds(),
                c.startTime().next(),
                c.weather(),
                c.starterKit(),
                c.startingCamp()));
    settingRow(
        4,
        "beforedayone.config.weather",
        () -> config.weather().translationKey(),
        c ->
            new ModConfig(
                c.prepareNewWorlds(),
                c.startTime(),
                c.weather().next(),
                c.starterKit(),
                c.startingCamp()));
    settingRow(
        4,
        "beforedayone.config.kit",
        () -> config.starterKit().translationKey(),
        c ->
            new ModConfig(
                c.prepareNewWorlds(),
                c.startTime(),
                c.weather(),
                c.starterKit().next(),
                c.startingCamp()));
    settingRow(
        4,
        "beforedayone.config.camp",
        () -> config.startingCamp() ? "beforedayone.config.on" : "beforedayone.config.off",
        c ->
            new ModConfig(
                c.prepareNewWorlds(),
                c.startTime(),
                c.weather(),
                c.starterKit(),
                !c.startingCamp()));
    doneRow();
  }

  private void settingRow(
      int gapAbove, String labelKey, Supplier<String> valueKey, UnaryOperator<ModConfig> next) {
    Supplier<Component> label =
        () -> Component.translatable(labelKey, Component.translatable(valueKey.get()));
    buttonRow(
        gapAbove,
        Button.builder(
                label.get(),
                b -> {
                  config = next.apply(config);
                  ModConfigFile.save(path, config);
                  b.setMessage(label.get());
                })
            .bounds(0, 0, 200, BUTTON_HEIGHT)
            .build());
  }
}
