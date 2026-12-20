package dev.cjber.beforedayone.client;

import net.minecraft.client.gui.screens.Screen;

/** Loader-specific client hooks and screens. */
public interface ClientPlatform {
  static ClientPlatform get() {
    if (Holder.INSTANCE == null) {
      throw new IllegalStateException("Before Day One client platform has not been installed");
    }
    return Holder.INSTANCE;
  }

  static void set(ClientPlatform platform) {
    Holder.INSTANCE = platform;
  }

  final class Holder {
    private static ClientPlatform INSTANCE;
  }

  Screen modSettingsScreen(Screen parent);
}
