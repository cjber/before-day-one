package dev.cjber.beforedayone;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentStateManager;

public final class PreparationTests implements FabricGameTest {
  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "frozen")
  public void frozenWorldAcceptsRulesThenResumes(TestContext context) {
    var world = context.getWorld();
    var server = world.getServer();
    var state = Preparation.of(server);
    long time = world.getTime();
    var rules = server.getGameRules();
    boolean original = rules.getBoolean(GameRules.KEEP_INVENTORY);
    context.assertTrue(!state.isPreparing(), "An existing world starts normally");
    state.begin();
    try {
      var player =
          new ServerPlayerEntity(server, world, new GameProfile(UUID.randomUUID(), "Builder"));
      player.hurtTime = 8;
      player.playerTick();
      context.assertTrue(player.hurtTime == 8, "Player timers changed during setup");
      world.tick(() -> false);
      context.assertTrue(world.getTime() == time, "World time changed during setup");
      var edited = rules.copy();
      edited.get(GameRules.KEEP_INVENTORY).set(!original, null);
      rules.setAllValues(edited, server);
      context.assertTrue(
          rules.getBoolean(GameRules.KEEP_INVENTORY) != original, "Rule edit was lost");
    } finally {
      state.finish(server);
      rules.get(GameRules.KEEP_INVENTORY).set(original, server);
    }
    context.waitAndRun(
        3,
        () -> {
          context.assertTrue(world.getTime() > time, "World time stayed frozen after start");
          context.complete();
        });
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "persistence")
  public void savesPreparationAndCompletion(TestContext context) {
    var world = context.getWorld().getServer().getOverworld();
    var server = world.getServer();
    var storage = world.getPersistentStateManager();
    var directory = server.getSavePath(WorldSavePath.ROOT).resolve("data").toFile();
    var state = Preparation.load(storage);
    state.begin();
    state.setStartTime(server, StartTime.SUNSET);
    state.setWeather(server, StartWeather.RAIN);
    state.setKit(StarterKit.FARMER);
    storage.save();
    try {
      var disk = new PersistentStateManager(directory, server.getDataFixer());
      var restored = Preparation.load(disk);
      context.assertTrue(restored.isPreparing(), "An unfinished session must reopen");
      context.assertTrue(restored.startTime() == StartTime.SUNSET, "Start time was lost");
      context.assertTrue(restored.weather() == StartWeather.RAIN, "Weather was lost");
      context.assertTrue(restored.kit() == StarterKit.FARMER, "Starter kit was lost");
    } finally {
      state.finish(server);
      storage.save();
    }
    var disk = new PersistentStateManager(directory, server.getDataFixer());
    context.assertTrue(
        !Preparation.load(disk).isPreparing(), "A completed session must stay finished");
    context.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "conditions")
  public void startConditionsApplyToWorld(TestContext context) {
    var world = context.getWorld();
    var server = world.getServer();
    var state = Preparation.of(server);
    var properties = world.getLevelProperties();
    long originalTime = world.getTimeOfDay();
    boolean originalRaining = properties.isRaining();
    boolean originalThundering = properties.isThundering();
    state.begin();
    try {
      state.setStartTime(server, StartTime.NOON);
      context.assertTrue(
          world.getTimeOfDay() == StartTime.NOON.ticks(), "Start time did not reach the world");
      state.setWeather(server, StartWeather.THUNDER);
      context.assertTrue(properties.isRaining(), "Thunder weather must rain");
      context.assertTrue(properties.isThundering(), "Thunder weather must thunder");
      state.setWeather(server, StartWeather.CLEAR);
      context.assertTrue(!properties.isRaining(), "Clear weather must stop rain");
      context.assertTrue(!properties.isThundering(), "Clear weather must stop thunder");
      state.setWeather(server, StartWeather.RAIN);
      context.assertTrue(properties.isRaining(), "Rain weather must rain");
      context.assertTrue(!properties.isThundering(), "Rain weather must not thunder");
      world.setTimeOfDay(0);
      world.setWeather(6000, 0, false, false);
      state.finish(server);
      context.assertTrue(!state.isPreparing(), "Finishing must leave preparation");
      context.assertTrue(
          world.getTimeOfDay() == StartTime.NOON.ticks(), "Finish must apply the start time");
      context.assertTrue(properties.isRaining(), "Finish must apply the weather");
    } finally {
      state.finish(server);
      world.setTimeOfDay(originalTime);
      world.setWeather(6000, 0, originalRaining, originalThundering);
    }
    context.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "defaults")
  public void configDefaultsSeedANewSession(TestContext context) {
    var world = context.getWorld();
    var server = world.getServer();
    var state = Preparation.of(server);
    var properties = world.getLevelProperties();
    long originalTime = world.getTimeOfDay();
    boolean originalRaining = properties.isRaining();
    boolean originalThundering = properties.isThundering();
    ModConfig config = new ModConfig(true, StartTime.SUNSET, StartWeather.RAIN, StarterKit.FARMER);
    state.begin(config.startTime(), config.weather(), config.starterKit());
    try {
      context.assertTrue(state.isPreparing(), "Configured new world must start preparing");
      context.assertTrue(state.startTime() == StartTime.SUNSET, "Configured start time was lost");
      context.assertTrue(state.weather() == StartWeather.RAIN, "Configured weather was lost");
      context.assertTrue(state.kit() == StarterKit.FARMER, "Configured starter kit was lost");
      state.applyStartConditions(world);
      context.assertTrue(
          world.getTimeOfDay() == StartTime.SUNSET.ticks(), "Configured time did not apply");
      context.assertTrue(properties.isRaining(), "Configured rain did not apply");
      context.assertTrue(!properties.isThundering(), "Configured rain must not thunder");
    } finally {
      state.finish(server);
      world.setTimeOfDay(originalTime);
      world.setWeather(6000, 0, originalRaining, originalThundering);
    }
    context.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "kit")
  public void starterKitItemsReachThePlayer(TestContext context) {
    var world = context.getWorld();
    var server = world.getServer();
    var player =
        new ServerPlayerEntity(server, world, new GameProfile(UUID.randomUUID(), "Builder"));
    StarterKitItems.give(player, StarterKit.BUILDER);
    for (StarterKit.ItemSpec spec : StarterKit.BUILDER.items()) {
      Item item = Registries.ITEM.get(new Identifier(spec.itemId()));
      int count = 0;
      for (ItemStack stack : player.getInventory().main) {
        if (stack.isOf(item)) {
          count += stack.getCount();
        }
      }
      context.assertTrue(
          count == spec.count(), "Kit item count mismatch for " + spec.itemId() + ": " + count);
    }
    var empty = new ServerPlayerEntity(server, world, new GameProfile(UUID.randomUUID(), "Empty"));
    StarterKitItems.give(empty, StarterKit.NONE);
    context.assertTrue(empty.getInventory().isEmpty(), "The none kit must give no items");
    context.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = "presets")
  public void rulePresetsChangeRulesAndAllowEdits(TestContext context) {
    var server = context.getWorld().getServer();
    var rules = server.getGameRules();
    var snapshot = rules.copy();
    try {
      RulePresets.apply(server, RulePreset.BUILDER);
      context.assertTrue(rules.getBoolean(GameRules.KEEP_INVENTORY), "Builder keeps inventory");
      context.assertTrue(
          !rules.getBoolean(GameRules.DO_MOB_GRIEFING), "Builder stops mob griefing");
      context.assertTrue(!rules.getBoolean(GameRules.DO_FIRE_TICK), "Builder stops fire spread");
      context.assertTrue(rules.getBoolean(GameRules.DISABLE_RAIDS), "Builder disables raids");
      rules.get(GameRules.KEEP_INVENTORY).set(false, server);
      context.assertTrue(
          !rules.getBoolean(GameRules.KEEP_INVENTORY), "Rules stay editable after a preset");
      RulePresets.apply(server, RulePreset.CHALLENGING);
      context.assertTrue(
          !rules.getBoolean(GameRules.NATURAL_REGENERATION), "Challenging stops regeneration");
      context.assertTrue(
          rules.getBoolean(GameRules.DO_MOB_GRIEFING), "Challenging allows griefing");
      RulePresets.apply(server, RulePreset.DEFAULT);
      var defaults = new GameRules();
      context.assertTrue(
          rules.getBoolean(GameRules.KEEP_INVENTORY)
              == defaults.getBoolean(GameRules.KEEP_INVENTORY),
          "Default preset restores vanilla rules");
    } finally {
      rules.setAllValues(snapshot, server);
    }
    context.complete();
  }
}
