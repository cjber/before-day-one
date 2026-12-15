package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.ServerWorldProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin implements Preparation.Session {
  @Unique private volatile Preparation beforedayone$state = new Preparation();

  @Inject(method = "setupSpawn", at = @At("RETURN"))
  private static void beforedayone$prepareNewWorld(
      ServerWorld world,
      ServerWorldProperties properties,
      boolean bonusChest,
      boolean debugWorld,
      CallbackInfo ci) {
    if (world.getServer().isSingleplayer()
        && properties.getGameMode() == GameMode.SURVIVAL
        && !debugWorld) {
      Preparation.load(world.getPersistentStateManager()).begin();
    }
  }

  @Inject(method = "loadWorld", at = @At("RETURN"))
  private void beforedayone$loadSession(CallbackInfo ci) {
    MinecraftServer server = (MinecraftServer) (Object) this;
    if (server.isSingleplayer()) {
      beforedayone$state = Preparation.load(server.getOverworld().getPersistentStateManager());
    }
  }

  @Override
  public Preparation beforedayone$getPreparation() {
    return beforedayone$state;
  }
}
