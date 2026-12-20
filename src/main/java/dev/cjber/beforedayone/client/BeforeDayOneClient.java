package dev.cjber.beforedayone.client;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;

/** Opens the preparation screen while a new single-player world waits at spawn. */
public final class BeforeDayOneClient {
  private BeforeDayOneClient() {}

  public static void tick(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server != null
        && client.player != null
        && ClientCompat.screen(client) == null
        && Preparation.of(server).isPreparing()) {
      ClientCompat.setScreen(client, new PreparationScreen(server));
    }
  }

  public static Screen configScreen(Screen parent) {
    return new ConfigScreen(parent);
  }
}
