package dev.cjber.beforedayone.neoforge;

import dev.cjber.beforedayone.BeforeDayOne;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;

@Mod(BeforeDayOne.MOD_ID)
public final class NeoForgeEntrypoint {
  public NeoForgeEntrypoint(IEventBus modBus) {
    BeforeDayOne.init(new NeoForgePlatform(modBus));
    modBus.addListener(NeoForgeEntrypoint::refuseVanillaClients);
    //? if >=1.21.11 {
    /*if (FMLEnvironment.getDist().isClient()) {
      NeoForgeClient.init(modBus);
    }
    *///?} else {
    if (FMLEnvironment.dist.isClient()) {
      NeoForgeClient.init(modBus);
    }
    //?}
  }

  // Vanilla clients cannot decode the mod's registry entries, and the loader only refuses clients
  // that run it.
  private static void refuseVanillaClients(RegisterConfigurationTasksEvent event) {
    ServerConfigurationPacketListener listener = event.getListener();
    if (!listener.getConnection().isMemoryConnection()
        && listener.getConnectionType().isOther()) {
      listener.disconnect(BeforeDayOne.CLIENT_REQUIRED);
    }
  }
}
