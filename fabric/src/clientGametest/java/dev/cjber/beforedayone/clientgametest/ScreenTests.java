package dev.cjber.beforedayone.clientgametest;

import dev.cjber.beforedayone.Preparation;
import dev.cjber.beforedayone.client.BeforeDayOneClient;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Draws every panel screen, first from the title screen as a mod list opens it, then in a world.
 */
@SuppressWarnings("UnstableApiUsage")
public final class ScreenTests implements FabricClientGameTest {
  private static final int SCREEN_TICKS = 5;

  @Override
  public void runTest(ClientGameTestContext context) {
    context.waitForScreen(TitleScreen.class);
    context.setScreen(() -> BeforeDayOneClient.configScreen(new TitleScreen()));
    shoot(context, "title-settings");
    context.clickScreenButton("gui.done");
    context.waitForScreen(TitleScreen.class);

    // The client and server tick together, and a server that is behind skips its chunk tasks unless
    // it sprints. Without this the world never loads where a frame takes longer than a tick.
    ServerLifecycleEvents.SERVER_STARTED.register(
        server -> server.tickRateManager().requestGameToSprint(Integer.MAX_VALUE));
    try (TestSingleplayerContext world = context.worldBuilder().create()) {
      for (int ticks = 0; !context.tryClickScreenButton("beforedayone.starting"); ticks++) {
        if (ticks == ClientGameTestContext.DEFAULT_TIMEOUT) {
          throw new AssertionError("The preparation screen did not open");
        }
        context.waitTick();
      }
      shootAndClose(context, "world-starting");
      open(context, "beforedayone.kit", "world-kit");
      open(context, "beforedayone.presets", "world-presets");
      open(context, "beforedayone.mods", "world-settings");
      shoot(context, "world-preparation");
      context.clickScreenButton("beforedayone.start");
      context.waitForScreen(null);
      world
          .getServer()
          .runOnServer(server -> {
            if (Preparation.of(server).isPreparing()) {
              throw new AssertionError("Start left the world in preparation");
            }
          });
    }
  }

  private static void open(ClientGameTestContext context, String button, String shot) {
    context.clickScreenButton(button);
    shootAndClose(context, shot);
  }

  private static void shootAndClose(ClientGameTestContext context, String shot) {
    shoot(context, shot);
    context.clickScreenButton("gui.done");
  }

  private static void shoot(ClientGameTestContext context, String shot) {
    context.waitTicks(SCREEN_TICKS);
    context.takeScreenshot(shot);
  }
}
