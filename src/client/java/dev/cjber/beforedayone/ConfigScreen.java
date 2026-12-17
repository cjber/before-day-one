package dev.cjber.beforedayone;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

final class ConfigScreen extends Screen {
  private final Screen parent;
  private final Path path;
  private ModConfig config;

  ConfigScreen(Screen parent) {
    super(Text.translatable("beforedayone.config.title"));
    this.parent = parent;
    this.path = FabricLoader.getInstance().getConfigDir().resolve(ModConfigFile.FILE_NAME);
    this.config = ModConfigFile.load(path);
  }

  @Override
  protected void init() {
    int center = width / 2;
    int top = height / 2 - 56;
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable("beforedayone.config.prepare", onOff(config.prepareNewWorlds())),
                b ->
                    update(
                        new ModConfig(
                            !config.prepareNewWorlds(),
                            config.startTime(),
                            config.weather(),
                            config.starterKit())))
            .dimensions(center - 100, top, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable(
                    "beforedayone.config.time",
                    Text.translatable(config.startTime().translationKey())),
                b ->
                    update(
                        new ModConfig(
                            config.prepareNewWorlds(),
                            config.startTime().next(),
                            config.weather(),
                            config.starterKit())))
            .dimensions(center - 100, top + 24, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable(
                    "beforedayone.config.weather",
                    Text.translatable(config.weather().translationKey())),
                b ->
                    update(
                        new ModConfig(
                            config.prepareNewWorlds(),
                            config.startTime(),
                            config.weather().next(),
                            config.starterKit())))
            .dimensions(center - 100, top + 48, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable(
                    "beforedayone.config.kit",
                    Text.translatable(config.starterKit().translationKey())),
                b ->
                    update(
                        new ModConfig(
                            config.prepareNewWorlds(),
                            config.startTime(),
                            config.weather(),
                            config.starterKit().next())))
            .dimensions(center - 100, top + 72, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(center - 100, top + 106, 200, 20)
            .build());
  }

  private static Text onOff(boolean value) {
    return Text.translatable(value ? "beforedayone.config.on" : "beforedayone.config.off");
  }

  private void update(ModConfig next) {
    config = next;
    ModConfigFile.save(path, config);
    clearAndInit();
  }

  @Override
  public void close() {
    client.setScreen(parent);
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    Backdrop.render(context, width, height);
    int center = width / 2;
    context.drawCenteredTextWithShadow(textRenderer, title, center, height / 2 - 88, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer,
        Text.translatable("beforedayone.config.hint"),
        center,
        height / 2 - 72,
        0xcbded9);
    super.render(context, mouseX, mouseY, delta);
  }
}
