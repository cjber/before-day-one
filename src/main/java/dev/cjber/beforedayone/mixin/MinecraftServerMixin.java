package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin implements Preparation.Session {
  @Unique private volatile Preparation beforedayone$state = new Preparation();

  // No loader API exposes a new single-player world's spawn setup or its session load.
  //? if >=1.21.11 {
  /*@Inject(method = "setInitialSpawn", at = @At("RETURN"))
  private static void beforedayone$prepareNewWorld(
      ServerLevel world,
      ServerLevelData properties,
      boolean bonusChest,
      boolean debugWorld,
      net.minecraft.server.level.progress.LevelLoadListener listener,
      CallbackInfo ci) {
    Preparation.prepareNewWorld(world, properties, debugWorld);
  }
  *///?} else {
  @Inject(method = "setInitialSpawn", at = @At("RETURN"))
  private static void beforedayone$prepareNewWorld(
      ServerLevel world,
      ServerLevelData properties,
      boolean bonusChest,
      boolean debugWorld,
      CallbackInfo ci) {
    Preparation.prepareNewWorld(world, properties, debugWorld);
  }
  //?}

//? if >=26.4.1 {
  /*// The clock manager advances before ServerLevel.tick in tickChildren on 26.4.1, so a
  // preparation hold must skip its tick as well or the sky time keeps moving.
  @org.spongepowered.asm.mixin.injection.Redirect(
      method = "tickChildren",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/clock/ServerClockManager;tick()V"))
  private void beforedayone$holdClock(net.minecraft.world.clock.ServerClockManager clockManager) {
    if (!Preparation.of((MinecraftServer) (Object) this).isPreparing()) {
      clockManager.tick();
    }
  }
  *///?}

  @Inject(method = "loadLevel", at = @At("RETURN"))
  private void beforedayone$loadSession(CallbackInfo ci) {
    MinecraftServer server = (MinecraftServer) (Object) this;
    if (server.isSingleplayer()) {
      beforedayone$state = Preparation.load(server.overworld());
      if (beforedayone$state.isPreparing()) {
        beforedayone$state.applyStartConditions(server.overworld());
      }
    }
  }

  @Override
  public Preparation beforedayone$getPreparation() {
    return beforedayone$state;
  }
}
