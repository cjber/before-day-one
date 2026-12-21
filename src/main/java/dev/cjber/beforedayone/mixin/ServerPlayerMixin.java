package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.Compat;
import dev.cjber.beforedayone.Preparation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
  // The connection ticks its player independently of ServerLevel.tick, and loader tick events run
  // after the player's own timers have advanced.
  @Inject(method = "doTick", at = @At("HEAD"), cancellable = true)
  private void beforedayone$holdPlayer(CallbackInfo ci) {
    ServerPlayer player = (ServerPlayer) (Object) this;
    ServerLevel level = Compat.serverLevel(player);
    if (Preparation.of(level.getServer()).isPreparing()) {
      ci.cancel();
    }
  }
}
