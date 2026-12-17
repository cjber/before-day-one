package dev.cjber.beforedayone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class RulePresetTest {
  @Test
  void worldRuleNamesAreUnique() {
    Set<String> names = new HashSet<>();
    for (WorldRule rule : WorldRule.values()) {
      assertTrue(names.add(rule.vanillaName()), "Duplicate rule name: " + rule.vanillaName());
      assertFalse(rule.vanillaName().isBlank());
    }
  }

  @Test
  void presetIdsAreUnique() {
    Set<String> ids = new HashSet<>();
    for (RulePreset preset : RulePreset.values()) {
      assertTrue(ids.add(preset.id()), "Duplicate preset id: " + preset.id());
    }
  }

  @Test
  void defaultPresetResetsEverything() {
    assertTrue(RulePreset.DEFAULT.changes().isEmpty());
  }

  @Test
  void builderPresetRelaxesSurvival() {
    var changes = RulePreset.BUILDER.changes();
    assertEquals(Boolean.TRUE, changes.get(WorldRule.KEEP_INVENTORY));
    assertEquals(Boolean.FALSE, changes.get(WorldRule.DO_MOB_GRIEFING));
    assertEquals(Boolean.FALSE, changes.get(WorldRule.DO_FIRE_TICK));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.DISABLE_RAIDS));
  }

  @Test
  void presetsOnlyReferenceKnownRules() {
    for (RulePreset preset : RulePreset.values()) {
      for (WorldRule rule : preset.changes().keySet()) {
        assertTrue(rule != null, "Preset has a null rule: " + preset);
        assertEquals("beforedayone.preset." + preset.id(), preset.translationKey());
        assertEquals(preset.translationKey() + ".desc", preset.descriptionKey());
      }
    }
  }

  @Test
  void challengingPresetTurnsRegenerationOffAndHazardsOn() {
    var changes = RulePreset.CHALLENGING.changes();
    assertEquals(Boolean.FALSE, changes.get(WorldRule.KEEP_INVENTORY));
    assertEquals(Boolean.FALSE, changes.get(WorldRule.NATURAL_REGENERATION));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.DO_MOB_GRIEFING));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.DO_FIRE_TICK));
    assertEquals(Boolean.FALSE, changes.get(WorldRule.DISABLE_RAIDS));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.FALL_DAMAGE));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.FIRE_DAMAGE));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.DROWNING_DAMAGE));
    assertEquals(Boolean.TRUE, changes.get(WorldRule.FREEZE_DAMAGE));
  }
}
