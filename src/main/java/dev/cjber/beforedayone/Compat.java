package dev.cjber.beforedayone;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
//? if >=1.21.11 {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?} else {
import net.minecraft.world.level.GameRules;
//?}

/** Version differences that more than one shared class meets. */
public final class Compat {
  private Compat() {}

  public static BlockBehaviour.Properties copyProperties(Block block) {
    //? if >=1.21 {
    return BlockBehaviour.Properties.ofFullCopy(block);
    //?} else {
/*    return BlockBehaviour.Properties.copy(block);
*///?}
  }

  public static BlockBehaviour.Properties woolSound(BlockBehaviour.Properties properties) {
    //? if >=26.4.1 {
    /*return properties.sound(
        net.minecraft.world.level.block.sounds.BlockSoundSets.WOOL);
    *///?} else {
    return properties.sound(net.minecraft.world.level.block.SoundType.WOOL);
    //?}
  }

  public static BlockBehaviour.Properties blockProperties(
      BlockBehaviour.Properties properties, ResourceLocation id) {
    //? if >=1.21.11 {
    /*return properties.setId(ResourceKey.create(Registries.BLOCK, id));
    *///?} else {
    return properties;
    //?}
  }

  public static Item.Properties itemProperties(Item.Properties properties, ResourceLocation id) {
    //? if >=1.21.11 {
    /*return properties
        .setId(ResourceKey.create(Registries.ITEM, id))
        .useBlockDescriptionPrefix();
    *///?} else {
    return properties;
    //?}
  }

  public static Item item(String id) {
    //? if >=1.21.11 {
    /*return BuiltInRegistries.ITEM.getValue(Ids.parse(id));
    *///?} else {
    return BuiltInRegistries.ITEM.get(Ids.parse(id));
    //?}
  }

  public static InteractionResult sidedSuccess(boolean clientSide) {
    //? if >=1.21.11 {
    /*return clientSide ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    *///?} else {
    return InteractionResult.sidedSuccess(clientSide);
    //?}
  }

  public static void sendOverlay(ServerPlayer player, Component text) {
    //? if >=26.4.1 {
    /*player.sendSystemMessage(text, true);
    *///?} else {
    player.displayClientMessage(text, true);
    //?}
  }

  public static ServerLevel serverLevel(ServerPlayer player) {
    //? if >=1.21.11 {
    /*return player.level();
    *///?} else {
    return player.serverLevel();
    //?}
  }

  public static boolean isSingleplayerOwner(MinecraftServer server, GameProfile profile) {
    //? if >=1.21.11 {
    /*return server.isSingleplayerOwner(new net.minecraft.server.players.NameAndId(profile));
    *///?} else {
    return server.isSingleplayerOwner(profile);
    //?}
  }

  public static int topY(ServerLevel level, int x, int z) {
    return level.getHeight(
        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
  }

  public static int minY(ServerLevel level) {
    //? if >=1.21.11 {
    /*return level.getMinY();
    *///?} else {
    return level.getMinBuildHeight();
    //?}
  }

  public static void setDayTime(ServerLevel level, long ticks) {
    //? if >=26.4.1 {
    /*Holder<net.minecraft.world.clock.WorldClock> clock =
        level.dimensionType().defaultClock().orElseThrow();
    level.clockManager().setTotalTicks(clock, ticks);
    *///?} else {
    level.setDayTime(ticks);
    //?}
  }

  public static long dayTime(ServerLevel level) {
    //? if >=26.4.1 {
    /*return level.getOverworldClockTime();
    *///?} else {
    return level.getDayTime();
    //?}
  }

  public static void setWeather(ServerLevel level, StartWeather weather) {
    int clear = weather == StartWeather.CLEAR ? 6000 : 0;
    int duration = weather == StartWeather.CLEAR ? 0 : 6000;
    boolean raining = weather != StartWeather.CLEAR;
    boolean thundering = weather == StartWeather.THUNDER;
    //? if >=26.4.1 {
    /*level.getServer().setWeatherParameters(clear, duration, raining, thundering);
    *///?} else {
    level.setWeatherParameters(clear, duration, raining, thundering);
    //?}
  }

  public static boolean isRaining(ServerLevel level) {
    //? if >=26.4.1 {
    /*return level.getServer().getWeatherData().isRaining();
    *///?} else {
    return level.getLevelData().isRaining();
    //?}
  }

  public static boolean isThundering(ServerLevel level) {
    //? if >=26.4.1 {
    /*return level.getServer().getWeatherData().isThundering();
    *///?} else {
    return level.getLevelData().isThundering();
    //?}
  }


  public static void setWeatherParameters(
      ServerLevel level, int clearTime, int rainTime, boolean raining, boolean thundering) {
    //? if >=26.4.1 {
    /*level
        .getServer()
        .setWeatherParameters(clearTime, rainTime, raining, thundering);
    *///?} else {
    level.setWeatherParameters(clearTime, rainTime, raining, thundering);
    //?}
  }

  public static void copyBlockEntityData(
      net.minecraft.world.level.block.entity.BlockEntity from,
      net.minecraft.world.level.block.entity.BlockEntity to,
      ServerLevel level) {
    //? if >=1.21.11 {
    /*net.minecraft.world.level.storage.TagValueOutput output =
        net.minecraft.world.level.storage.TagValueOutput.createWithContext(
            net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
    from.saveWithFullMetadata(output);
    to.loadWithComponents(
        net.minecraft.world.level.storage.TagValueInput.create(
            net.minecraft.util.ProblemReporter.DISCARDING,
            level.registryAccess(),
            output.buildResult()));
    *///?} elif >=1.21 {
    to.loadWithComponents(from.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
    //?} else {
    /*to.load(from.saveWithFullMetadata());
    *///?}
  }

  public static void setRespawn(ServerPlayer player, BlockPos pos) {
    //? if >=1.21.11 {
    /*ServerLevel level = player.level();
    net.minecraft.world.level.storage.LevelData.RespawnData data =
        net.minecraft.world.level.storage.LevelData.RespawnData.of(
            level.dimension(), pos, 0.0f, 0.0f);
    player.setRespawnPosition(new ServerPlayer.RespawnConfig(data, true), false);
    *///?} else {
    player.setRespawnPosition(
        serverLevel(player).dimension(), pos, 0.0f, true, false);
    //?}
  }

  public static void clearRespawnAt(ServerPlayer player, ServerLevel level, BlockPos pos) {
    //? if >=1.21.11 {
    /*ServerPlayer.RespawnConfig config = player.getRespawnConfig();
    if (config != null
        && config.respawnData().dimension().equals(level.dimension())
        && pos.equals(config.respawnData().pos())) {
      player.setRespawnPosition(null, false);
    }
    *///?} else {
    if (level.dimension().equals(player.getRespawnDimension())
        && pos.equals(player.getRespawnPosition())) {
      player.setRespawnPosition(level.dimension(), null, 0.0f, false, false);
    }
    //?}
  }

  public static boolean respawnForced(ServerPlayer player) {
    //? if >=1.21.11 {
    /*ServerPlayer.RespawnConfig config = player.getRespawnConfig();
    return config != null && config.forced();
    *///?} else {
    return player.isRespawnForced();
    //?}
  }

  public static BlockPos respawnPosition(ServerPlayer player) {
    //? if >=1.21.11 {
    /*ServerPlayer.RespawnConfig config = player.getRespawnConfig();
    return config == null ? null : config.respawnData().pos();
    *///?} else {
    return player.getRespawnPosition();
    //?}
  }

  public static void applyPreset(MinecraftServer server, RulePreset preset) {
    //? if >=1.21.11 {
    /*net.minecraft.world.level.gamerules.GameRules rules = server.overworld().getGameRules();
    net.minecraft.world.level.gamerules.GameRules edited =
        new net.minecraft.world.level.gamerules.GameRules(
            net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
    if (preset != RulePreset.DEFAULT) {
      for (var change : preset.changes().entrySet()) {
        applyNewRule(edited, change.getKey(), change.getValue(), server);
      }
    }
    rules.setAll(edited, server);
    *///?} else {
    GameRules rules = server.getGameRules();
    if (preset == RulePreset.DEFAULT) {
      rules.assignFrom(new GameRules(), server);
      return;
    }
    GameRules edited = new GameRules();
    for (var change : preset.changes().entrySet()) {
      applyOldRule(edited, change.getKey(), change.getValue(), server);
    }
    rules.assignFrom(edited, server);
    //?}
  }

  public static boolean rule(MinecraftServer server, WorldRule rule) {
    //? if >=1.21.11 {
    /*net.minecraft.world.level.gamerules.GameRules rules = server.overworld().getGameRules();
    return switch (rule) {
      case KEEP_INVENTORY -> rules.get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY);
      case DO_MOB_GRIEFING -> rules.get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);
      case DO_FIRE_TICK ->
          rules.get(net.minecraft.world.level.gamerules.GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER) > 0;
      case NATURAL_REGENERATION ->
          rules.get(net.minecraft.world.level.gamerules.GameRules.NATURAL_HEALTH_REGENERATION);
      case DO_IMMEDIATE_RESPAWN ->
          rules.get(net.minecraft.world.level.gamerules.GameRules.IMMEDIATE_RESPAWN);
      case DISABLE_RAIDS -> !rules.get(net.minecraft.world.level.gamerules.GameRules.RAIDS);
      case FALL_DAMAGE -> rules.get(net.minecraft.world.level.gamerules.GameRules.FALL_DAMAGE);
      case FIRE_DAMAGE -> rules.get(net.minecraft.world.level.gamerules.GameRules.FIRE_DAMAGE);
      case DROWNING_DAMAGE -> rules.get(net.minecraft.world.level.gamerules.GameRules.DROWNING_DAMAGE);
      case FREEZE_DAMAGE -> rules.get(net.minecraft.world.level.gamerules.GameRules.FREEZE_DAMAGE);
      case DO_INSOMNIA -> rules.get(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS);
      case DO_PATROL_SPAWNING -> rules.get(net.minecraft.world.level.gamerules.GameRules.SPAWN_PATROLS);
      case DO_TRADER_SPAWNING ->
          rules.get(net.minecraft.world.level.gamerules.GameRules.SPAWN_WANDERING_TRADERS);
    };
    *///?} else {
    GameRules rules = server.getGameRules();
    return switch (rule) {
      case KEEP_INVENTORY -> rules.getBoolean(GameRules.RULE_KEEPINVENTORY);
      case DO_MOB_GRIEFING -> rules.getBoolean(GameRules.RULE_MOBGRIEFING);
      case DO_FIRE_TICK -> rules.getBoolean(GameRules.RULE_DOFIRETICK);
      case NATURAL_REGENERATION -> rules.getBoolean(GameRules.RULE_NATURAL_REGENERATION);
      case DO_IMMEDIATE_RESPAWN -> rules.getBoolean(GameRules.RULE_DO_IMMEDIATE_RESPAWN);
      case DISABLE_RAIDS -> rules.getBoolean(GameRules.RULE_DISABLE_RAIDS);
      case FALL_DAMAGE -> rules.getBoolean(GameRules.RULE_FALL_DAMAGE);
      case FIRE_DAMAGE -> rules.getBoolean(GameRules.RULE_FIRE_DAMAGE);
      case DROWNING_DAMAGE -> rules.getBoolean(GameRules.RULE_DROWNING_DAMAGE);
      case FREEZE_DAMAGE -> rules.getBoolean(GameRules.RULE_FREEZE_DAMAGE);
      case DO_INSOMNIA -> rules.getBoolean(GameRules.RULE_DOINSOMNIA);
      case DO_PATROL_SPAWNING -> rules.getBoolean(GameRules.RULE_DO_PATROL_SPAWNING);
      case DO_TRADER_SPAWNING -> rules.getBoolean(GameRules.RULE_DO_TRADER_SPAWNING);
    };
    //?}
  }

  public static void setRule(MinecraftServer server, WorldRule rule, boolean value) {
    //? if >=1.21.11 {
    /*net.minecraft.world.level.gamerules.GameRules rules = server.overworld().getGameRules();
    applyNewRule(rules, rule, value, server);
    *///?} else {
    applyOldRule(server.getGameRules(), rule, value, server);
    //?}
  }

  //? if >=1.21.11 {
  /*private static void applyNewRule(
      net.minecraft.world.level.gamerules.GameRules rules,
      WorldRule rule,
      boolean value,
      MinecraftServer server) {
    switch (rule) {
      case KEEP_INVENTORY -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY, value, server);
      case DO_MOB_GRIEFING -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING, value, server);
      case DO_FIRE_TICK -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER,
          value
              ? net.minecraft.world.level.gamerules.GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER
                  .defaultValue()
              : 0,
          server);
      case NATURAL_REGENERATION -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.NATURAL_HEALTH_REGENERATION,
          value,
          server);
      case DO_IMMEDIATE_RESPAWN -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.IMMEDIATE_RESPAWN, value, server);
      case DISABLE_RAIDS -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.RAIDS, !value, server);
      case FALL_DAMAGE -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.FALL_DAMAGE, value, server);
      case FIRE_DAMAGE -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.FIRE_DAMAGE, value, server);
      case DROWNING_DAMAGE -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.DROWNING_DAMAGE, value, server);
      case FREEZE_DAMAGE -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.FREEZE_DAMAGE, value, server);
      case DO_INSOMNIA -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS, value, server);
      case DO_PATROL_SPAWNING -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.SPAWN_PATROLS, value, server);
      case DO_TRADER_SPAWNING -> rules.set(
          net.minecraft.world.level.gamerules.GameRules.SPAWN_WANDERING_TRADERS, value, server);
    }
  }
  *///?} else {
  private static void applyOldRule(
      GameRules rules, WorldRule rule, boolean value, MinecraftServer server) {
    switch (rule) {
      case KEEP_INVENTORY -> rules.getRule(GameRules.RULE_KEEPINVENTORY).set(value, server);
      case DO_MOB_GRIEFING -> rules.getRule(GameRules.RULE_MOBGRIEFING).set(value, server);
      case DO_FIRE_TICK -> rules.getRule(GameRules.RULE_DOFIRETICK).set(value, server);
      case NATURAL_REGENERATION ->
          rules.getRule(GameRules.RULE_NATURAL_REGENERATION).set(value, server);
      case DO_IMMEDIATE_RESPAWN ->
          rules.getRule(GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(value, server);
      case DISABLE_RAIDS -> rules.getRule(GameRules.RULE_DISABLE_RAIDS).set(value, server);
      case FALL_DAMAGE -> rules.getRule(GameRules.RULE_FALL_DAMAGE).set(value, server);
      case FIRE_DAMAGE -> rules.getRule(GameRules.RULE_FIRE_DAMAGE).set(value, server);
      case DROWNING_DAMAGE -> rules.getRule(GameRules.RULE_DROWNING_DAMAGE).set(value, server);
      case FREEZE_DAMAGE -> rules.getRule(GameRules.RULE_FREEZE_DAMAGE).set(value, server);
      case DO_INSOMNIA -> rules.getRule(GameRules.RULE_DOINSOMNIA).set(value, server);
      case DO_PATROL_SPAWNING -> rules.getRule(GameRules.RULE_DO_PATROL_SPAWNING).set(value, server);
      case DO_TRADER_SPAWNING -> rules.getRule(GameRules.RULE_DO_TRADER_SPAWNING).set(value, server);
    }
  }
  //?}
}
