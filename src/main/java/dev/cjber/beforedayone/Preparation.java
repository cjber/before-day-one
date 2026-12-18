package dev.cjber.beforedayone;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

public final class Preparation extends PersistentState {
  private static final String SAVE_KEY = "beforedayone";
  // Only the local server writes this flag. Its client reads it to open the setup screen.
  private volatile boolean preparing;
  private volatile StartTime startTime = StartTime.MORNING;
  private volatile StartWeather weather = StartWeather.CLEAR;
  private volatile StarterKit kit = StarterKit.NONE;
  private volatile boolean camp;

  public static Preparation of(MinecraftServer server) {
    return ((Session) server).beforedayone$getPreparation();
  }

  public static Preparation load(PersistentStateManager storage) {
    return storage.getOrCreate(Preparation::read, Preparation::new, SAVE_KEY);
  }

  static Preparation read(NbtCompound tag) {
    Preparation state = new Preparation();
    state.preparing = tag.getBoolean("Preparing");
    state.startTime = StartTime.fromStored(tag.getString("StartTime"));
    state.weather = StartWeather.fromStored(tag.getString("Weather"));
    state.kit = StarterKit.fromStored(tag.getString("Kit"));
    state.camp = tag.getBoolean("Camp");
    return state;
  }

  @Override
  public NbtCompound writeNbt(NbtCompound tag) {
    tag.putBoolean("Preparing", preparing);
    tag.putString("StartTime", startTime.id());
    tag.putString("Weather", weather.id());
    tag.putString("Kit", kit.id());
    tag.putBoolean("Camp", camp);
    return tag;
  }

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
    markDirty();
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
    markDirty();
    applyStartTime(server.getOverworld());
  }

  public void setWeather(MinecraftServer server, StartWeather value) {
    weather = value;
    markDirty();
    applyWeather(server.getOverworld(), value);
  }

  public void setKit(StarterKit value) {
    kit = value;
    markDirty();
  }

  public void setCamp(boolean value) {
    camp = value;
    markDirty();
  }

  public void applyStartConditions(ServerWorld world) {
    applyStartTime(world);
    applyWeather(world, weather);
  }

  private void applyStartTime(ServerWorld world) {
    world.setTimeOfDay(startTime.ticks());
  }

  private static void applyWeather(ServerWorld world, StartWeather value) {
    switch (value) {
      case CLEAR -> world.setWeather(6000, 0, false, false);
      case RAIN -> world.setWeather(0, 6000, true, false);
      case THUNDER -> world.setWeather(0, 6000, true, true);
    }
  }

  public void finish(MinecraftServer server) {
    if (!preparing) {
      return;
    }
    preparing = false;
    markDirty();
    applyStartConditions(server.getOverworld());
    server.getPlayerManager().getPlayerList().forEach(this::deliverKit);
  }

  /** Puts the starter kit in a new camp's crate, or in the player's inventory without one. */
  public void deliverKit(ServerPlayerEntity player) {
    var bedroll =
        camp
            ? Camp.build(player.getServerWorld(), player.getBlockPos(), StarterKitItems.stacks(kit))
            : Optional.<BlockPos>empty();
    if (bedroll.isPresent()) {
      BedrollBlock.setRespawn(player, bedroll.get());
    } else if (kit != StarterKit.NONE) {
      StarterKitItems.give(player, kit);
    }
  }

  public interface Session {
    Preparation beforedayone$getPreparation();
  }
}
