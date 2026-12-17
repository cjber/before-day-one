package dev.cjber.beforedayone;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class StartingConditionsScreen extends PanelScreen {
  private final IntegratedServer server;
  private StartTime startTime;
  private StartWeather weather;

  StartingConditionsScreen(Screen parent, IntegratedServer server) {
    super(Text.translatable("beforedayone.starting"), parent);
    this.server = server;
    Preparation state = Preparation.of(server);
    this.startTime = state.startTime();
    this.weather = state.weather();
  }

  @Override
  protected void addRows() {
    textRow(6, Text.translatable("beforedayone.starting.hint"), TEXT_COLOUR);
    buttonRow(
        12,
        ButtonWidget.builder(
                timeLabel(),
                b -> {
                  StartTime next = startTime.next();
                  startTime = next;
                  server.execute(() -> Preparation.of(server).setStartTime(server, next));
                  b.setMessage(timeLabel());
                })
            .build(),
        ButtonWidget.builder(
                weatherLabel(),
                b -> {
                  StartWeather next = weather.next();
                  weather = next;
                  server.execute(() -> Preparation.of(server).setWeather(server, next));
                  b.setMessage(weatherLabel());
                })
            .build());
    doneRow();
  }

  private Text timeLabel() {
    return Text.translatable(
        "beforedayone.time.button", Text.translatable(startTime.translationKey()));
  }

  private Text weatherLabel() {
    return Text.translatable(
        "beforedayone.weather.button", Text.translatable(weather.translationKey()));
  }
}
