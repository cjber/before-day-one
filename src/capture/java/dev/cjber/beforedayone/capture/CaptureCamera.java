package dev.cjber.beforedayone.capture;

import net.minecraft.util.math.Vec3d;

/** A camera position that replaces the third-person one, so a scene can be framed freely. */
public record CaptureCamera(Vec3d pos, float yaw, float pitch) {
  private static CaptureCamera active;

  /** The camera in use, or null while the game places its own. */
  public static CaptureCamera active() {
    return active;
  }

  void activate() {
    active = this;
  }
}
