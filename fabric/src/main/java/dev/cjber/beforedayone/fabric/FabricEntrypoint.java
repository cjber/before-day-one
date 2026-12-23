package dev.cjber.beforedayone.fabric;

import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.Ids;
import net.fabricmc.api.ModInitializer;
//? if >=1.21.1 && <1.21.11 {
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
//?}

public final class FabricEntrypoint implements ModInitializer {
  @Override
  public void onInitialize() {
    BeforeDayOne.init(new FabricPlatform());
    //? if >=1.21.1 && <1.21.11 {
    // Fabric API of this version stays silent when a client cannot receive registry sync;
    // newer versions refuse such clients themselves.
    ServerConfigurationConnectionEvents.BEFORE_CONFIGURE.register(
        (handler, server) -> {
          if (server.isSingleplayerOwner(handler.getOwner())) {
            return;
          }
          if (!ServerConfigurationNetworking.canSend(
              handler, Ids.of("fabric", "registry/sync/direct"))) {
            handler.disconnect(BeforeDayOne.CLIENT_REQUIRED);
          }
        });
    //?}
  }
}
