package dev.cjber.beforedayone.forge;

import dev.cjber.beforedayone.BeforeDayOne;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerNegotiationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod(BeforeDayOne.MOD_ID)
public final class ForgeEntrypoint {
  @SuppressWarnings("removal")
  public ForgeEntrypoint() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    BeforeDayOne.init(new ForgePlatform(modBus));
    MinecraftForge.EVENT_BUS.addListener(ForgeEntrypoint::refuseVanillaClients);
    if (FMLEnvironment.dist == Dist.CLIENT) {
      ForgeClientEntrypoint.init();
    }
  }

  // Forge accepts vanilla clients unless a mod registers a network channel, and this mod has none.
  private static void refuseVanillaClients(PlayerNegotiationEvent event) {
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null
        || server.isSingleplayerOwner(event.getProfile())
        || event.getConnection().isMemoryConnection()
        || !NetworkHooks.isVanillaConnection(event.getConnection())) {
      return;
    }
    if (event.getConnection().getPacketListener() instanceof ServerLoginPacketListenerImpl login) {
      login.disconnect(BeforeDayOne.CLIENT_REQUIRED);
    }
  }
}
