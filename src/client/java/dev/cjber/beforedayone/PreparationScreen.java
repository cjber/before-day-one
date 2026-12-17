package dev.cjber.beforedayone;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;

final class PreparationScreen extends Screen {
  private final IntegratedServer server;

  PreparationScreen(IntegratedServer server) {
    super(Text.translatable("beforedayone.title"));
    this.server = server;
  }

  @Override
  protected void init() {
    int center = width / 2;
    int top = Math.max(64, height / 2 - 56);
    int halfWidth = 146;
    int gap = 8;
    int left = center - halfWidth - gap / 2;
    int right = center + gap / 2;
    button(
        "beforedayone.starting",
        left,
        top,
        halfWidth,
        () -> client.setScreen(new StartingConditionsScreen(this, server)));
    button(
        "beforedayone.kit",
        right,
        top,
        halfWidth,
        () -> client.setScreen(new StarterKitScreen(this, server)));
    button("beforedayone.rules", left, top + 22, halfWidth, this::editRules);
    button(
        "beforedayone.presets",
        right,
        top + 22,
        halfWidth,
        () -> client.setScreen(new RulePresetsScreen(this, server)));
    boolean modMenu = FabricLoader.getInstance().isModLoaded("modmenu");
    button(
                modMenu ? "beforedayone.mods" : "beforedayone.modmenu",
                center - 100,
                top + 44,
                200,
                () -> client.setScreen(ModMenuIntegration.screen(this)))
            .active =
        modMenu;
    button(
        "beforedayone.start",
        center - 100,
        top + 74,
        200,
        () ->
            server.execute(() -> {
              Preparation.of(server).finish(server);
              client.execute(() -> {
                if (client.currentScreen == this) client.setScreen(null);
              });
            }));
    button(
        "menu.returnToMenu",
        center - 100,
        top + 98,
        200,
        () -> {
          if (client.world != null) client.world.disconnect();
          client.disconnect(new MessageScreen(Text.translatable("menu.savingLevel")));
          client.setScreen(new TitleScreen());
        });
  }

  private ButtonWidget button(String key, int x, int y, int width, Runnable action) {
    return addDrawableChild(
        ButtonWidget.builder(Text.translatable(key), b -> action.run())
            .dimensions(x, y, width, 20)
            .build());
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
  public boolean shouldPause() {
    return false;
  }

  @Override
  public boolean shouldCloseOnEsc() {
    return false;
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    Backdrop.render(context, width, height);
    int center = width / 2;
    int top = Math.max(64, height / 2 - 56);
    context.drawCenteredTextWithShadow(textRenderer, title, center, top - 48, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer, Text.translatable("beforedayone.frozen"), center, top - 32, 0xcbded9);
    Preparation state = Preparation.of(server);
    context.drawCenteredTextWithShadow(
        textRenderer,
        Text.translatable(
            "beforedayone.summary",
            Text.translatable(state.startTime().translationKey()),
            Text.translatable(state.weather().translationKey()),
            Text.translatable(state.kit().translationKey())),
        center,
        top - 14,
        0xe6e6e6);
    super.render(context, mouseX, mouseY, delta);
  }
}
