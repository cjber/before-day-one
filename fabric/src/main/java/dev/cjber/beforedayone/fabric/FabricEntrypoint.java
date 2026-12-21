package dev.cjber.beforedayone.fabric;

import dev.cjber.beforedayone.BeforeDayOne;
import net.fabricmc.api.ModInitializer;

public final class FabricEntrypoint implements ModInitializer {
  @Override
  public void onInitialize() {
    BeforeDayOne.init(new FabricPlatform());
  }
}
