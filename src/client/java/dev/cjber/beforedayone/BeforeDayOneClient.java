package dev.cjber.beforedayone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.server.integrated.IntegratedServer;

public final class BeforeDayOneClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            IntegratedServer server = client.getServer();
            if (server != null && client.player != null && client.currentScreen == null
                    && Preparation.of(server).isPreparing()) {
                client.setScreen(new PreparationScreen(server));
            }
        });
    }
}
