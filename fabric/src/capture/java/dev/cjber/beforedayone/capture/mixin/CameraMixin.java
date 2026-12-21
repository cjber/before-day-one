package dev.cjber.beforedayone.capture.mixin;

import dev.cjber.beforedayone.capture.CaptureCamera;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Puts the camera where the scene wants it. Fabric API has no event to set the camera's position or
 * rotation.
 */
@Mixin(Camera.class)
abstract class CameraMixin {
  @Shadow
  protected abstract void setPosition(Vec3 pos);

  @Shadow
  protected abstract void setRotation(float yaw, float pitch);

  @Inject(method = "setup", at = @At("RETURN"))
  private void beforedayone$placeCamera(
      BlockGetter area,
      Entity focusedEntity,
      boolean thirdPerson,
      boolean inverseView,
      float tickDelta,
      CallbackInfo ci) {
    CaptureCamera camera = CaptureCamera.active();
    if (camera != null) {
      setRotation(camera.yaw(), camera.pitch());
      setPosition(camera.pos());
    }
  }
}
