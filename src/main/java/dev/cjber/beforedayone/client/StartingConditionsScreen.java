package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.Preparation;
import dev.cjber.beforedayone.StartTime;
import dev.cjber.beforedayone.StartWeather;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;

final class StartingConditionsScreen extends PanelScreen {
  private final IntegratedServer server;
  private StartTime startTime;
  private StartWeather weather;
  private boolean camp;

  StartingConditionsScreen(Screen parent, IntegratedServer server) {
    super(Component.translatable("beforedayone.starting"), parent);
    this.server = server;
    Preparation state = Preparation.of(server);
    this.startTime = state.startTime();
    this.weather = state.weather();
    this.camp = state.camp();
  }

  @Override
  protected void addRows() {
    textRow(6, Component.translatable("beforedayone.starting.hint"), TEXT_COLOUR);
    buttonRow(
        12,
        Button.builder(
                timeLabel(),
                b -> {
                  StartTime next = startTime.next();
                  startTime = next;
                  server.execute(() -> Preparation.of(server).setStartTime(server, next));
                  b.setMessage(timeLabel());
                })
            .bounds(0, 0, 200, BUTTON_HEIGHT)
            .build(),
        Button.builder(
                weatherLabel(),
                b -> {
                  StartWeather next = weather.next();
                  weather = next;
                  server.execute(() -> Preparation.of(server).setWeather(server, next));
                  b.setMessage(weatherLabel());
                })
            .bounds(0, 0, 200, BUTTON_HEIGHT)
            .build());
    buttonRow(
        4,
        Button.builder(
                campLabel(),
                b -> {
                  boolean next = !camp;
                  camp = next;
                  server.execute(() -> Preparation.of(server).setCamp(next));
                  b.setMessage(campLabel());
                })
            .bounds(0, 0, 200, BUTTON_HEIGHT)
            .build());
    doneRow();
  }

  private Component timeLabel() {
    return Component.translatable(
        "beforedayone.time.button", Component.translatable(startTime.translationKey()));
  }

  private Component campLabel() {
    return Component.translatable(
        "beforedayone.camp.button",
        Component.translatable(camp ? "beforedayone.config.on" : "beforedayone.config.off"));
  }

  private Component weatherLabel() {
    return Component.translatable(
        "beforedayone.weather.button", Component.translatable(weather.translationKey()));
  }
}
