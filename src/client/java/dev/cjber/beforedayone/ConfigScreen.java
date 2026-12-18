package dev.cjber.beforedayone;

import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

final class ConfigScreen extends PanelScreen {
  private final Path path;
  private ModConfig config;

  ConfigScreen(Screen parent) {
    super(Text.translatable("beforedayone.config.title"), parent);
    this.path = FabricLoader.getInstance().getConfigDir().resolve(ModConfigFile.FILE_NAME);
    this.config = ModConfigFile.load(path);
  }

  @Override
  protected void addRows() {
    textRow(6, Text.translatable("beforedayone.config.hint"), TEXT_COLOUR);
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

  /** Adds a button that shows a setting, and moves it to its next value and saves when pressed. */
  private void settingRow(
      int gapAbove, String labelKey, Supplier<String> valueKey, UnaryOperator<ModConfig> next) {
    Supplier<Text> label = () -> Text.translatable(labelKey, Text.translatable(valueKey.get()));
    buttonRow(
        gapAbove,
        ButtonWidget.builder(
                label.get(),
                b -> {
                  config = next.apply(config);
                  ModConfigFile.save(path, config);
                  b.setMessage(label.get());
                })
            .build());
  }
}
