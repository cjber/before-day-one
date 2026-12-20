package dev.cjber.beforedayone.neoforge;

import dev.cjber.beforedayone.client.BeforeDayOneClient;
import dev.cjber.beforedayone.client.ClientPlatform;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

final class NeoForgeClient {
  private NeoForgeClient() {}

  static void init(IEventBus modBus) {
    ClientPlatform.set(parent -> BeforeDayOneClient.configScreen(parent));
    NeoForge.EVENT_BUS.addListener(
        ClientTickEvent.Post.class, event -> BeforeDayOneClient.tick(Minecraft.getInstance()));
  }
}
