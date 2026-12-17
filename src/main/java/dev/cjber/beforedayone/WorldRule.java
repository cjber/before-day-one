package dev.cjber.beforedayone;

public enum WorldRule {
  KEEP_INVENTORY("keepInventory", false),
  DO_MOB_SPAWNING("doMobSpawning", true),
  DO_MOB_GRIEFING("doMobGriefing", true),
  DO_FIRE_TICK("doFireTick", true),
  DO_DAYLIGHT_CYCLE("doDaylightCycle", true),
  DO_WEATHER_CYCLE("doWeatherCycle", true),
  NATURAL_REGENERATION("naturalRegeneration", true),
  DO_IMMEDIATE_RESPAWN("doImmediateRespawn", false),
  DISABLE_RAIDS("disableRaids", false),
  FALL_DAMAGE("fallDamage", true),
  FIRE_DAMAGE("fireDamage", true),
  DROWNING_DAMAGE("drowningDamage", true),
  FREEZE_DAMAGE("freezeDamage", true),
  DO_INSOMNIA("doInsomnia", true),
  DO_PATROL_SPAWNING("doPatrolSpawning", true),
  DO_TRADER_SPAWNING("doTraderSpawning", true);

  private final String vanillaName;
  private final boolean defaultValue;

  WorldRule(String vanillaName, boolean defaultValue) {
    this.vanillaName = vanillaName;
    this.defaultValue = defaultValue;
  }

  public String vanillaName() {
    return vanillaName;
  }

  public boolean defaultValue() {
    return defaultValue;
  }
}
