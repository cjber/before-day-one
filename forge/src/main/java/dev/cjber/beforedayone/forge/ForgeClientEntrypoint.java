package dev.cjber.beforedayone.forge;

import dev.cjber.beforedayone.client.BeforeDayOneClient;
import dev.cjber.beforedayone.client.ClientPlatform;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

final class ForgeClientEntrypoint {
  private ForgeClientEntrypoint() {}

  static void init() {
    ClientPlatform.set(parent -> BeforeDayOneClient.configScreen(parent));
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.NORMAL,
        false,
        TickEvent.ClientTickEvent.class,
        event -> {
          if (event.phase == TickEvent.Phase.END) {
            BeforeDayOneClient.tick(Minecraft.getInstance());
          }
        });
  }
}
