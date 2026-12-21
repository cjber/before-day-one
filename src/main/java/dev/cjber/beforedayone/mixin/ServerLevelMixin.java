package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
  // No loader API lets us skip a world tick while still delivering chunks to the joining client.
  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void beforedayone$holdSimulation(BooleanSupplier keepTicking, CallbackInfo ci) {
    ServerLevel world = (ServerLevel) (Object) this;
    if (Preparation.of(world.getServer()).isPreparing()) {
      // Deliver terrain to the joining client without ticking loaded chunks.
      world.getChunkSource().tick(keepTicking, false);
      ci.cancel();
    }
  }
}
