package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.Preparation;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;

final class PreparationScreen extends PanelScreen {
  private final IntegratedServer server;

  PreparationScreen(IntegratedServer server) {
    super(Component.translatable("beforedayone.title"), null);
    this.server = server;
  }

  @Override
  protected void addRows() {
    textRow(6, Component.translatable("beforedayone.frozen"), TEXT_COLOUR);
    textRow(4, font.lineHeight, this::summary, 0xFFFFE080);
    buttonRow(
        12,
        opens("beforedayone.starting", () -> new StartingConditionsScreen(this, server)),
        opens("beforedayone.kit", () -> new StarterKitScreen(this, server)));
    buttonRow(
        4,
        button(Component.translatable("beforedayone.rules"), this::editRules),
        opens("beforedayone.presets", () -> new RulePresetsScreen(this, server)));
    buttonRow(
        4,
        opens(
            "beforedayone.mods",
            () -> ClientPlatform.get().modSettingsScreen(this)));
    buttonRow(12, button(Component.translatable("beforedayone.start"), this::startSurvival));
    buttonRow(4, button(Component.translatable("menu.returnToMenu"), this::quit));
  }

  private Button opens(String key, Supplier<Screen> screen) {
    return button(
        Component.translatable(key), () -> ClientCompat.setScreen(minecraft, screen.get()));
  }

  private Component summary() {
    Preparation state = Preparation.of(server);
    return Component.translatable(
        "beforedayone.summary",
        Component.translatable(state.startTime().translationKey()),
        Component.translatable(state.weather().translationKey()),
        Component.translatable(state.kit().translationKey()),
        Component.translatable(state.camp() ? "beforedayone.camp.on" : "beforedayone.camp.off"));
  }

  private void startSurvival() {
    server.execute(
        () -> {
          Preparation.of(server).finish(server);
          minecraft.execute(
              () -> {
                if (ClientCompat.screen(minecraft) == this) {
                  ClientCompat.setScreen(minecraft, null);
                }
              });
        });
  }

  private void quit() {
    //? if <1.21 {
    /*if (minecraft.level != null) {
      minecraft.level.disconnect();
    }
    minecraft.clearLevel(
        new net.minecraft.client.gui.screens.GenericDirtMessageScreen(
            Component.translatable("menu.savingLevel")));
    ClientCompat.setScreen(minecraft, new TitleScreen());
    *///?} elif <1.21.11 {
    if (minecraft.level != null) {
      minecraft.level.disconnect();
    }
    minecraft.disconnect(
        new net.minecraft.client.gui.screens.GenericMessageScreen(
            Component.translatable("menu.savingLevel")));
    ClientCompat.setScreen(minecraft, new TitleScreen());
    //?} else {
    /*minecraft.disconnectFromWorld(
        net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE);
    *///?}
  }

  private void editRules() {
    server.execute(
        () -> {
          //? if >=26.4.1 {
          /*var rules =
              server
                  .overworld()
                  .getGameRules()
                  .copy(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
          minecraft.execute(
              () -> {
                if (ClientCompat.screen(minecraft) != this) {
                  return;
                }
                ClientCompat.setScreen(
                    minecraft,
                    new net.minecraft.client.gui.screens.worldselection
                        .WorldCreationGameRulesScreen(
                        rules,
                        selection -> {
                          selection.ifPresent(
                              edited ->
                                  server.execute(
                                      () -> {
                                        if (Preparation.of(server).isPreparing()) {
                                          server.overworld().getGameRules().setAll(edited, server);
                                        }
                                      }));
                          ClientCompat.setScreen(minecraft, this);
                        }));
              });
          *///?} elif >=1.21.11 {
          /*var rules =
              server
                  .overworld()
                  .getGameRules()
                  .copy(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
          minecraft.execute(
              () -> {
                if (ClientCompat.screen(minecraft) != this) {
                  return;
                }
                ClientCompat.setScreen(
                    minecraft,
                    new net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen(
                        rules,
                        selection -> {
                          selection.ifPresent(
                              edited ->
                                  server.execute(
                                      () -> {
                                        if (Preparation.of(server).isPreparing()) {
                                          server.overworld().getGameRules().setAll(edited, server);
                                        }
                                      }));
                          ClientCompat.setScreen(minecraft, this);
                        }));
              });
          *///?} else {
          var rules = server.getGameRules().copy();
          minecraft.execute(
              () -> {
                if (ClientCompat.screen(minecraft) != this) {
                  return;
                }
                ClientCompat.setScreen(
                    minecraft,
                    new net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen(
                        rules,
                        selection -> {
                          selection.ifPresent(
                              edited ->
                                  server.execute(
                                      () -> {
                                        if (Preparation.of(server).isPreparing()) {
                                          server.getGameRules().assignFrom(edited, server);
                                        }
                                      }));
                          ClientCompat.setScreen(minecraft, this);
                        }));
              });
          //?}
        });
  }

  @Override
  public boolean shouldCloseOnEsc() {
    return false;
  }
}
