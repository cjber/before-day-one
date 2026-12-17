package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Preparation;
import java.util.function.BooleanSupplier;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
abstract class ServerWorldMixin {
  // Fabric API has no event that can skip a world tick while still delivering chunks to the client.
  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void beforedayone$holdSimulation(BooleanSupplier keepTicking, CallbackInfo ci) {
    ServerWorld world = (ServerWorld) (Object) this;
    if (Preparation.of(world.getServer()).isPreparing()) {
      // Deliver terrain to the joining client without ticking loaded chunks.
      world.getChunkManager().tick(keepTicking, false);
      ci.cancel();
    }
  }
}
