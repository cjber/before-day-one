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
    int top = height / 2 - 35;
    button("beforedayone.rules", top, this::editRules);
    boolean modMenu = FabricLoader.getInstance().isModLoaded("modmenu");
    button(
                modMenu ? "beforedayone.mods" : "beforedayone.modmenu",
                top + 24,
                () -> client.setScreen(ModMenuIntegration.screen(this)))
            .active =
        modMenu;
    button(
        "beforedayone.start",
        top + 56,
        () ->
            server.execute(() -> {
              Preparation.of(server).finish();
              client.execute(() -> {
                if (client.currentScreen == this) client.setScreen(null);
              });
            }));
    button(
        "menu.returnToMenu",
        top + 80,
        () -> {
          if (client.world != null) client.world.disconnect();
          client.disconnect(new MessageScreen(Text.translatable("menu.savingLevel")));
          client.setScreen(new TitleScreen());
        });
  }

  private ButtonWidget button(String key, int y, Runnable action) {
    return addDrawableChild(
        ButtonWidget.builder(Text.translatable(key), b -> action.run())
            .dimensions(width / 2 - 100, y, 200, 20)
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
    renderBackground(context);
    int center = width / 2;
    context.drawCenteredTextWithShadow(textRenderer, title, center, height / 2 - 73, 0xffffff);
    context.drawCenteredTextWithShadow(
        textRenderer, Text.translatable("beforedayone.frozen"), center, height / 2 - 55, 0xcbded9);
    super.render(context, mouseX, mouseY, delta);
  }
}
