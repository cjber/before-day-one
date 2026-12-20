package dev.cjber.beforedayone.forge;

import dev.cjber.beforedayone.BeforeDayOne;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(BeforeDayOne.MOD_ID)
public final class ForgeEntrypoint {
  @SuppressWarnings("removal")
  public ForgeEntrypoint() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    BeforeDayOne.init(new ForgePlatform(modBus));
    if (FMLEnvironment.dist == Dist.CLIENT) {
      ForgeClientEntrypoint.init();
    }
  }
}
