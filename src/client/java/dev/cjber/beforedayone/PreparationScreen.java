package dev.cjber.beforedayone;

import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class PreparationScreen extends PanelScreen {
  private final IntegratedServer server;

  PreparationScreen(IntegratedServer server) {
    super(Text.translatable("beforedayone.title"), null);
    this.server = server;
  }

  @Override
  protected void addRows() {
    textRow(6, Text.translatable("beforedayone.frozen"), TEXT_COLOUR);
    textRow(4, textRenderer.fontHeight, this::summary, 0xffe080);
    buttonRow(
        12,
        opens("beforedayone.starting", () -> new StartingConditionsScreen(this, server)),
        opens("beforedayone.kit", () -> new StarterKitScreen(this, server)));
    buttonRow(
        4,
        button(Text.translatable("beforedayone.rules"), this::editRules),
        opens("beforedayone.presets", () -> new RulePresetsScreen(this, server)));
    if (FabricLoader.getInstance().isModLoaded("modmenu")) {
      buttonRow(4, opens("beforedayone.mods", () -> ModMenuIntegration.screen(this)));
    } else {
      ButtonWidget needsModMenu = button(Text.translatable("beforedayone.modmenu"), () -> {});
      needsModMenu.active = false;
      buttonRow(4, needsModMenu);
    }
    buttonRow(12, button(Text.translatable("beforedayone.start"), this::startSurvival));
    buttonRow(4, button(Text.translatable("menu.returnToMenu"), this::quit));
  }

  private ButtonWidget opens(String key, Supplier<Screen> screen) {
    return button(Text.translatable(key), () -> client.setScreen(screen.get()));
  }

  private Text summary() {
    Preparation state = Preparation.of(server);
    return Text.translatable(
        "beforedayone.summary",
        Text.translatable(state.startTime().translationKey()),
        Text.translatable(state.weather().translationKey()),
        Text.translatable(state.kit().translationKey()));
  }

  private void startSurvival() {
    server.execute(() -> {
      Preparation.of(server).finish(server);
      client.execute(() -> {
        if (client.currentScreen == this) client.setScreen(null);
      });
    });
  }

  private void quit() {
    if (client.world != null) client.world.disconnect();
    client.disconnect(new MessageScreen(Text.translatable("menu.savingLevel")));
    client.setScreen(new TitleScreen());
  }

  private void editRules() {
    server.execute(() -> {
      var rules = server.getGameRules().copy();
      client.execute(() -> {
        if (client.currentScreen != this) return;
        client.setScreen(
            new EditGameRulesScreen(
                rules,
                selection -> {
                  selection.ifPresent(edited ->
                      server.execute(() -> {
                        if (Preparation.of(server).isPreparing()) {
                          server.getGameRules().setAllValues(edited, server);
                        }
                      }));
                  client.setScreen(this);
                }));
      });
    });
  }

  @Override
  public boolean shouldCloseOnEsc() {
    return false;
  }
}
