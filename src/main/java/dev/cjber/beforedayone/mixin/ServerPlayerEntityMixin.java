package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
abstract class ServerPlayerEntityMixin {
  // The connection ticks its player independently of ServerWorld.tick, and Fabric API's tick
  // event runs after the timers have already advanced.
  @Inject(method = "playerTick", at = @At("HEAD"), cancellable = true)
  private void beforedayone$holdPlayer(CallbackInfo ci) {
    ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
    if (Preparation.of(player.getServerWorld().getServer()).isPreparing()) {
      ci.cancel();
    }
  }
}
