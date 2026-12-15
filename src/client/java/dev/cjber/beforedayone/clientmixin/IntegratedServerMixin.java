package dev.cjber.beforedayone.clientmixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
abstract class IntegratedServerMixin {
  @Inject(method = "openToLan", at = @At("HEAD"), cancellable = true)
  private void beforedayone$waitForSurvival(
      GameMode mode, boolean cheatsAllowed, int port, CallbackInfoReturnable<Boolean> ci) {
    if (Preparation.of((IntegratedServer) (Object) this).isPreparing()) {
      ci.setReturnValue(false);
    }
  }
}
