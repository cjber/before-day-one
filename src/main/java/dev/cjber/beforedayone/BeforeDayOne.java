package dev.cjber.beforedayone;

import net.minecraft.network.chat.Component;

public final class BeforeDayOne {
  public static final String MOD_ID = "beforedayone";
  // Plain text because a client without the mod has no language file for this message.
  public static final Component CLIENT_REQUIRED =
      Component.literal(
          "This server runs Before Day One. Install Before Day One and its required mods to join.");

  private BeforeDayOne() {}

  public static void init(Platform platform) {
    Platform.set(platform);
    ModBlocks.register(platform);
  }
}
