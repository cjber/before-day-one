package dev.cjber.beforedayone.capture.mixin;

import dev.cjber.beforedayone.capture.CaptureCamera;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraMixin {
  @Shadow
  protected abstract void setPos(Vec3d pos);

  @Shadow
  protected abstract void setRotation(float yaw, float pitch);

  @Inject(method = "update", at = @At("RETURN"))
  private void beforedayone$placeCamera(
      BlockView area,
      Entity focusedEntity,
      boolean thirdPerson,
      boolean inverseView,
      float tickDelta,
      CallbackInfo ci) {
    CaptureCamera camera = CaptureCamera.active();
    if (camera != null) {
      setRotation(camera.yaw(), camera.pitch());
      setPos(camera.pos());
    }
  }
}
