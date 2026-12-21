package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.clock.ServerClockManager")
abstract class ServerClockManagerMixin {
  @Shadow private MinecraftServer server;

  // No loader API lets a mod pause the server clock while the world tick is held.
  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void beforedayone$holdClock(CallbackInfo ci) {
    if (Preparation.of(server).isPreparing()) {
      ci.cancel();
    }
  }
}
