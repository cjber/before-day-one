package dev.cjber.beforedayone.fabric;

import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.Compat;
import dev.cjber.beforedayone.Ids;
import net.fabricmc.api.ModInitializer;
//? if <1.21 {
/*import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
*///?} else {
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
//?}

public final class FabricEntrypoint implements ModInitializer {
  // The path of the registry sync channel that a client with Fabric API declares.
  public static final String SYNC_CHANNEL =
      //? if >=1.21.11 {
      /*"registry/sync";
      *///?} else {
      "registry/sync/direct";
      //?}

  @Override
  public void onInitialize() {
    BeforeDayOne.init(new FabricPlatform());
    //? if <1.21 {
    /*// 1.20.1 has no configuration phase, and INIT already knows the client's channels from login.
    ServerPlayConnectionEvents.INIT.register(
        (handler, server) -> {
          if (Compat.isSingleplayerOwner(server, handler.getPlayer().getGameProfile())) {
            return;
          }
          if (!ServerPlayNetworking.canSend(
              handler, Ids.of("fabric", SYNC_CHANNEL))) {
            handler.disconnect(BeforeDayOne.CLIENT_REQUIRED);
          }
        });
    *///?} else {
    // Fabric API's own check is silent on 1.21.1 and names no mod on newer versions, so run first.
    var phase = Ids.of("beforedayone", "refuse_unmodded_clients");
    ServerConfigurationConnectionEvents.BEFORE_CONFIGURE.addPhaseOrdering(
        phase, Event.DEFAULT_PHASE);
    ServerConfigurationConnectionEvents.BEFORE_CONFIGURE.register(
        phase,
        (handler, server) -> {
          if (Compat.isSingleplayerOwner(server, handler.getOwner())) {
            return;
          }
          if (!ServerConfigurationNetworking.canSend(
              handler, Ids.of("fabric", SYNC_CHANNEL))) {
            handler.disconnect(BeforeDayOne.CLIENT_REQUIRED);
          }
        });
    //?}
  }
}
