package dev.cjber.beforedayone.clientmixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
abstract class IntegratedServerMixin {
  // No loader API exposes a hook that can veto opening the integrated server to LAN.
  //? if >=26.4.1 {
  /*@Inject(method = "publishServer(Lnet/minecraft/server/MinecraftServer$MultiplayerScope;ZI)Z", at = @At("HEAD"), cancellable = true)
  private void beforedayone$waitForSurvival(
      MinecraftServer.MultiplayerScope scope,
      boolean allowCommands,
      int port,
      CallbackInfoReturnable<Boolean> ci) {
    if (Preparation.of((MinecraftServer) (Object) this).isPreparing()) {
      ci.setReturnValue(false);
    }
  }

  @Inject(method = "publishServer(Lnet/minecraft/server/MinecraftServer$MultiplayerScope;I)Z", at = @At("HEAD"), cancellable = true)
  private void beforedayone$waitForSurvival(
      MinecraftServer.MultiplayerScope scope,
      int port,
      CallbackInfoReturnable<Boolean> ci) {
    if (Preparation.of((MinecraftServer) (Object) this).isPreparing()) {
      ci.setReturnValue(false);
    }
  }
  *///?} else {
  @Inject(method = "publishServer", at = @At("HEAD"), cancellable = true)
  private void beforedayone$waitForSurvival(
      net.minecraft.world.level.GameType mode,
      boolean allowCommands,
      int port,
      CallbackInfoReturnable<Boolean> ci) {
    if (Preparation.of((MinecraftServer) (Object) this).isPreparing()) {
      ci.setReturnValue(false);
    }
  }
  //?}
}
