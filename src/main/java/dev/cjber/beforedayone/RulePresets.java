package dev.cjber.beforedayone;

import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameRules;

public final class RulePresets {
  private RulePresets() {}

  public static void apply(MinecraftServer server, RulePreset preset) {
    GameRules rules = server.getGameRules();
    if (preset == RulePreset.DEFAULT) {
      rules.setAllValues(new GameRules(), server);
      return;
    }
    GameRules edited = rules.copy();
    for (Map.Entry<WorldRule, Boolean> change : preset.changes().entrySet()) {
      edited.get(key(change.getKey())).set(change.getValue(), null);
    }
    rules.setAllValues(edited, server);
  }

  private static GameRules.Key<GameRules.BooleanRule> key(WorldRule rule) {
    return switch (rule) {
      case KEEP_INVENTORY -> GameRules.KEEP_INVENTORY;
      case DO_MOB_SPAWNING -> GameRules.DO_MOB_SPAWNING;
      case DO_MOB_GRIEFING -> GameRules.DO_MOB_GRIEFING;
      case DO_FIRE_TICK -> GameRules.DO_FIRE_TICK;
      case DO_DAYLIGHT_CYCLE -> GameRules.DO_DAYLIGHT_CYCLE;
      case DO_WEATHER_CYCLE -> GameRules.DO_WEATHER_CYCLE;
      case NATURAL_REGENERATION -> GameRules.NATURAL_REGENERATION;
      case DO_IMMEDIATE_RESPAWN -> GameRules.DO_IMMEDIATE_RESPAWN;
      case DISABLE_RAIDS -> GameRules.DISABLE_RAIDS;
      case FALL_DAMAGE -> GameRules.FALL_DAMAGE;
      case FIRE_DAMAGE -> GameRules.FIRE_DAMAGE;
      case DROWNING_DAMAGE -> GameRules.DROWNING_DAMAGE;
      case FREEZE_DAMAGE -> GameRules.FREEZE_DAMAGE;
      case DO_INSOMNIA -> GameRules.DO_INSOMNIA;
      case DO_PATROL_SPAWNING -> GameRules.DO_PATROL_SPAWNING;
      case DO_TRADER_SPAWNING -> GameRules.DO_TRADER_SPAWNING;
    };
  }
}
