package dev.cjber.beforedayone.gametest.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("beforedayone_test")
public final class NeoForgeGameTests {
  public NeoForgeGameTests(IEventBus modBus) {
    modBus.addListener(this::onRegisterGameTests);
  }

  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(NeoForgePreparationTests.class);
  }
}
