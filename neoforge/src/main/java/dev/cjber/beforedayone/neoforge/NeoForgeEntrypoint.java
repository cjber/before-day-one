package dev.cjber.beforedayone.neoforge;

import dev.cjber.beforedayone.BeforeDayOne;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(BeforeDayOne.MOD_ID)
public final class NeoForgeEntrypoint {
  public NeoForgeEntrypoint(IEventBus modBus) {
    BeforeDayOne.init(new NeoForgePlatform(modBus));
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
}
