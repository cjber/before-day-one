package dev.cjber.beforedayone.fabric;

import dev.cjber.beforedayone.client.BeforeDayOneClient;
import dev.cjber.beforedayone.client.ClientPlatform;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FabricClientEntrypoint implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientPlatform.set(parent -> BeforeDayOneClient.configScreen(parent));
    ClientTickEvents.END_CLIENT_TICK.register(BeforeDayOneClient::tick);
  }
}
