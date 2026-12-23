package dev.cjber.beforedayone;

import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.ServerLevelData;
//? if >=1.21 {
import net.minecraft.util.datafix.DataFixTypes;
//?}
//? if >=1.21.11 {
/*import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedDataType;
*///?}

public final class Preparation extends SavedData {
  private static final String SAVE_KEY = "beforedayone";
  // Only the local server writes this flag. Its client reads it to open the setup screen.
  private volatile boolean preparing;
  private volatile StartTime startTime = StartTime.MORNING;
  private volatile StartWeather weather = StartWeather.CLEAR;
  private volatile StarterKit kit = StarterKit.NONE;
  private volatile boolean camp;

  //? if >=1.21.11 {
  /*private static final Codec<Preparation> CODEC =
      CompoundTag.CODEC.xmap(Preparation::readTag, Preparation::writeTag);
  *///?}
  //? if >=26.4.1 {
  /*private static final SavedDataType<Preparation> TYPE =
      new SavedDataType<>(
          Ids.of("minecraft", SAVE_KEY), Preparation::new, CODEC, DataFixTypes.LEVEL);
  *///?} elif >=1.21.11 {
  /*private static final SavedDataType<Preparation> TYPE =
      new SavedDataType<>(SAVE_KEY, Preparation::new, CODEC, DataFixTypes.LEVEL);
  *///?} elif >=1.21 {
  private static final SavedData.Factory<Preparation> FACTORY =
      new SavedData.Factory<>(Preparation::new, Preparation::read, DataFixTypes.LEVEL);
  //?}

  public static Preparation of(MinecraftServer server) {
    return ((Session) server).beforedayone$getPreparation();
  }

  public static Preparation load(ServerLevel level) {
    //? if >=1.21.11 {
    /*return level.getDataStorage().computeIfAbsent(TYPE);
    *///?} elif >=1.21 {
    return level.getDataStorage().computeIfAbsent(FACTORY, SAVE_KEY);
    //?} else {
    /*return level.getDataStorage()
        .computeIfAbsent(Preparation::readTag, Preparation::new, SAVE_KEY);
    *///?}
  }

  /** Starts preparation when a new single-player Survival world opens. */
  public static void prepareNewWorld(ServerLevel world, ServerLevelData properties, boolean debug) {
    if (world.getServer().isSingleplayer()
        && properties.getGameType() == GameType.SURVIVAL
        && !debug) {
      Path configPath = Platform.get().configDir().resolve(ModConfigFile.FILE_NAME);
      ModConfig config = ModConfigFile.load(configPath);
      if (!config.prepareNewWorlds()) {
        return;
      }
      Preparation state = Preparation.load(world);
      state.begin(
          config.startTime(), config.weather(), config.starterKit(), config.startingCamp());
      state.applyStartConditions(world);
    }
  }

  public static Preparation readTag(CompoundTag tag) {
    Preparation state = new Preparation();
    //? if >=1.21.11 {
    /*state.preparing = tag.getBoolean("Preparing").orElse(false);
    state.startTime = StartTime.fromStored(tag.getString("StartTime").orElse(""));
    state.weather = StartWeather.fromStored(tag.getString("Weather").orElse(""));
    state.kit = StarterKit.fromStored(tag.getString("Kit").orElse(""));
    state.camp = tag.getBoolean("Camp").orElse(false);
    *///?} else {
    state.preparing = tag.getBoolean("Preparing");
    state.startTime = StartTime.fromStored(tag.getString("StartTime"));
    state.weather = StartWeather.fromStored(tag.getString("Weather"));
    state.kit = StarterKit.fromStored(tag.getString("Kit"));
    state.camp = tag.getBoolean("Camp");
    //?}
    return state;
  }

  public CompoundTag writeTag() {
    CompoundTag tag = new CompoundTag();
    tag.putBoolean("Preparing", preparing);
    tag.putString("StartTime", startTime.id());
    tag.putString("Weather", weather.id());
    tag.putString("Kit", kit.id());
    tag.putBoolean("Camp", camp);
    return tag;
  }

  //? if >=1.21.11 {
  /*// Saved through the codec on 1.21.11 and newer.
  *///?} elif >=1.21 {
  @Override
  public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
    return writeTag();
  }

  private static Preparation read(
      CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
    return readTag(tag);
  }
  //?} else {
  /*@Override
  public CompoundTag save(CompoundTag tag) {
    return writeTag();
  }
  *///?}

  public boolean isPreparing() {
    return preparing;
  }

  public StartTime startTime() {
    return startTime;
  }

  public StartWeather weather() {
    return weather;
  }

  public StarterKit kit() {
    return kit;
  }

  public boolean camp() {
    return camp;
  }

  public void begin() {
    preparing = true;
    setDirty();
  }

  public void begin(StartTime time, StartWeather weather, StarterKit kit, boolean camp) {
    startTime = time;
    this.weather = weather;
    this.kit = kit;
    this.camp = camp;
    begin();
  }

  public void setStartTime(MinecraftServer server, StartTime value) {
    startTime = value;
    setDirty();
    Compat.setDayTime(server.overworld(), startTime.ticks());
  }

  public void setWeather(MinecraftServer server, StartWeather value) {
    weather = value;
    setDirty();
    Compat.setWeather(server.overworld(), value);
  }

  public void setKit(StarterKit value) {
    kit = value;
    setDirty();
  }

  public void setCamp(boolean value) {
    camp = value;
    setDirty();
  }

  public void applyStartConditions(ServerLevel world) {
    Compat.setDayTime(world, startTime.ticks());
    Compat.setWeather(world, weather);
  }

  public void finish(MinecraftServer server) {
    if (!preparing) {
      return;
    }
    preparing = false;
    setDirty();
    applyStartConditions(server.overworld());
    server
        .getPlayerList()
        .getPlayers()
        .forEach(player -> deliverKit(player).ifPresent(player::sendSystemMessage));
  }

  /**
   * Puts the starter kit in a new camp's crate, or in the player's inventory without one. Returns
   * the notice to send when the camp was chosen but not built.
   */
  public Optional<Component> deliverKit(ServerPlayer player) {
    ServerLevel world = Compat.serverLevel(player);
    Optional<BlockPos> bedroll =
        camp
            ? Camp.build(world, player.blockPosition(), StarterKitItems.stacks(kit))
            : Optional.empty();
    if (bedroll.isPresent()) {
      BedrollBlock.setRespawn(player, bedroll.get());
      if (bedroll.get().getY() < player.blockPosition().getY() - Camp.MAX_STEP) {
        moveBesideBedroll(world, player, bedroll.get());
      }
      return Optional.empty();
    }
    if (kit != StarterKit.NONE) {
      StarterKitItems.give(player, kit);
    }
    if (!camp) {
      return Optional.empty();
    }
    String key =
        kit == StarterKit.NONE ? "beforedayone.camp.skipped" : "beforedayone.camp.skipped.kit";
    return Optional.of(Component.translatable(key));
  }

  private static void moveBesideBedroll(
      ServerLevel world, ServerPlayer player, BlockPos bedroll) {
    RespawnAnchorBlock.findStandUpPosition(player.getType(), world, bedroll)
        .ifPresent(
            pos -> {
              player.teleportTo(pos.x, pos.y, pos.z);
              player.resetFallDistance();
            });
  }

  public interface Session {
    Preparation beforedayone$getPreparation();
  }
}
