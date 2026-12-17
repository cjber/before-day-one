package dev.cjber.beforedayone;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class StartingConditionsScreen extends Screen {
  private final Screen parent;
  private final IntegratedServer server;
  private StartTime startTime;
  private StartWeather weather;

  StartingConditionsScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.starting"));
    this.parent = parent;
    this.server = server;
    Preparation state = Preparation.of(server);
    this.startTime = state.startTime();
    this.weather = state.weather();
  }

  @Override
  protected void init() {
    int center = width / 2;
    int top = height / 2 - 36;
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable(
                    "beforedayone.time.button", Text.translatable(startTime.translationKey())),
                b -> {
                  StartTime next = startTime.next();
                  startTime = next;
                  server.execute(() -> Preparation.of(server).setStartTime(server, next));
                  clearAndInit();
                })
            .dimensions(center - 100, top, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(
                Text.translatable(
                    "beforedayone.weather.button", Text.translatable(weather.translationKey())),
                b -> {
                  StartWeather next = weather.next();
                  weather = next;
                  server.execute(() -> Preparation.of(server).setWeather(server, next));
                  clearAndInit();
                })
            .dimensions(center - 100, top + 24, 200, 20)
            .build());
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(center - 100, top + 56, 200, 20)
            .build());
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
    context.drawCenteredTextWithShadow(textRenderer, title, center, height / 2 - 72, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer,
        Text.translatable("beforedayone.starting.hint"),
        center,
        height / 2 - 56,
        0xcbded9);
    super.render(context, mouseX, mouseY, delta);
  }
}
