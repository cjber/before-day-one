package dev.cjber.beforedayone;

public final class BeforeDayOne {
  public static final String MOD_ID = "beforedayone";

  private BeforeDayOne() {}

  public static void init(Platform platform) {
    Platform.set(platform);
    ModBlocks.register(platform);
  }
}
