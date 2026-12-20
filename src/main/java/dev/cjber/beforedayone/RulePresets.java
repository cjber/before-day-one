package dev.cjber.beforedayone;

import net.minecraft.server.MinecraftServer;

public final class RulePresets {
  private RulePresets() {}

  public static void apply(MinecraftServer server, RulePreset preset) {
    Compat.applyPreset(server, preset);
  }
}
