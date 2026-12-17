package dev.cjber.beforedayone;

import java.util.Map;

public enum RulePreset {
  DEFAULT("default", Map.of()),
  BUILDER(
      "builder",
      Map.of(
          WorldRule.KEEP_INVENTORY, true,
          WorldRule.DO_MOB_GRIEFING, false,
          WorldRule.DO_FIRE_TICK, false,
          WorldRule.DISABLE_RAIDS, true)),
  CHALLENGING(
      "challenging",
      Map.ofEntries(
          Map.entry(WorldRule.KEEP_INVENTORY, false),
          Map.entry(WorldRule.NATURAL_REGENERATION, false),
          Map.entry(WorldRule.DO_MOB_GRIEFING, true),
          Map.entry(WorldRule.DO_FIRE_TICK, true),
          Map.entry(WorldRule.DISABLE_RAIDS, false),
          Map.entry(WorldRule.DO_IMMEDIATE_RESPAWN, false),
          Map.entry(WorldRule.FALL_DAMAGE, true),
          Map.entry(WorldRule.FIRE_DAMAGE, true),
          Map.entry(WorldRule.DROWNING_DAMAGE, true),
          Map.entry(WorldRule.FREEZE_DAMAGE, true),
          Map.entry(WorldRule.DO_INSOMNIA, true),
          Map.entry(WorldRule.DO_PATROL_SPAWNING, true),
          Map.entry(WorldRule.DO_TRADER_SPAWNING, true)));

  private final String id;
  private final Map<WorldRule, Boolean> changes;

  RulePreset(String id, Map<WorldRule, Boolean> changes) {
    this.id = id;
    this.changes = changes;
  }

  public String id() {
    return id;
  }

  public Map<WorldRule, Boolean> changes() {
    return changes;
  }

  public String translationKey() {
    return "beforedayone.preset." + id;
  }

  public String descriptionKey() {
    return translationKey() + ".desc";
  }
}
