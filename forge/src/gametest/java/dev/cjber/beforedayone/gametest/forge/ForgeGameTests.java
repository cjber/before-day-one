package dev.cjber.beforedayone.gametest.forge;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("beforedayone_test")
public final class ForgeGameTests {
  @SuppressWarnings("removal")
  public ForgeGameTests() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    modBus.addListener(this::onRegisterGameTests);
  }

  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(ForgePreparationTests.class);
  }
}
