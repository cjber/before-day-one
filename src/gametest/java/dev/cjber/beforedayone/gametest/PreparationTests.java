package dev.cjber.beforedayone.gametest;

import dev.cjber.beforedayone.BedrollBlock;
import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.Camp;
import dev.cjber.beforedayone.Compat;
import dev.cjber.beforedayone.Ids;
import dev.cjber.beforedayone.ModBlocks;
import dev.cjber.beforedayone.ModConfig;
import dev.cjber.beforedayone.Preparation;
import dev.cjber.beforedayone.RulePreset;
import dev.cjber.beforedayone.RulePresets;
import dev.cjber.beforedayone.StartTime;
import dev.cjber.beforedayone.StartWeather;
import dev.cjber.beforedayone.StarterKit;
import dev.cjber.beforedayone.StarterKitItems;
import dev.cjber.beforedayone.SupplyCrateBlockEntity;
import dev.cjber.beforedayone.WorldRule;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
//? if >=1.21.1 {
import net.minecraft.network.protocol.common.ServerboundPongPacket;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.1 {
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
//?}
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Shared game tests run by every loader cell. */
@SuppressWarnings("removal")
public final class PreparationTests {
  public void frozenWorldAcceptsRulesThenResumes(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    Preparation state = Preparation.of(server);
    long time = world.getGameTime();
    long dayTime = Compat.dayTime(world);
    boolean original = Compat.rule(server, WorldRule.KEEP_INVENTORY);
    context.assertTrue(!state.isPreparing(), "An existing world starts normally");
    state.begin();
    try {
      ServerPlayer player = mockPlayer(context);
      player.hurtTime = 8;
      player.doTick();
      context.assertTrue(player.hurtTime == 8, "Player timers changed during setup");
      world.tick(() -> false);
      context.assertTrue(world.getGameTime() == time, "World tick time changed during setup");
      context.assertTrue(Compat.dayTime(world) == dayTime, "World day time changed during setup");
      //? if >=26.4.1 {
      /*long beforeClock = Compat.dayTime(world);
      server.clockManager().tick();
      context.assertTrue(
          Compat.dayTime(world) == beforeClock, "Server clock advanced during setup");
      *///?}
      Compat.setRule(server, WorldRule.KEEP_INVENTORY, !original);
      context.assertTrue(
          Compat.rule(server, WorldRule.KEEP_INVENTORY) != original, "Rule edit was lost");
    } finally {
      state.finish(server);
      Compat.setRule(server, WorldRule.KEEP_INVENTORY, original);
    }
    //? if >=26.4.1 {
    /*long resumedClock = Compat.dayTime(world);
    server.clockManager().tick();
    context.assertTrue(
        Compat.dayTime(world) != resumedClock, "Server clock stayed frozen after start");
    *///?}
    context.runAfterDelay(
        3,
        () -> {
          context.assertTrue(world.getGameTime() > time, "World time stayed frozen after start");
          context.succeed();
        });
  }

  public void savesPreparationAndCompletion(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    Preparation state = Preparation.load(world);
    state.begin();
    state.setStartTime(server, StartTime.SUNSET);
    state.setWeather(server, StartWeather.RAIN);
    state.setKit(StarterKit.FARMER);
    try {
      CompoundTag saved = state.writeTag();
      Preparation restored = Preparation.readTag(saved);
      context.assertTrue(restored.isPreparing(), "An unfinished session must reopen");
      context.assertTrue(restored.startTime() == StartTime.SUNSET, "Start time was lost");
      context.assertTrue(restored.weather() == StartWeather.RAIN, "Weather was lost");
      context.assertTrue(restored.kit() == StarterKit.FARMER, "Starter kit was lost");
    } finally {
      state.finish(server);
    }
    Preparation completed = Preparation.readTag(state.writeTag());
    context.assertTrue(!completed.isPreparing(), "A completed session must stay finished");
    context.succeed();
  }

  public void startConditionsApplyToWorld(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    Preparation state = Preparation.of(server);
    long originalTime = Compat.dayTime(world);
    boolean originalRaining = Compat.isRaining(world);
    boolean originalThundering = Compat.isThundering(world);
    state.begin();
    try {
      state.setStartTime(server, StartTime.NOON);
      context.assertTrue(
          Compat.dayTime(world) == StartTime.NOON.ticks(), "Start time did not reach the world");
      state.setWeather(server, StartWeather.THUNDER);
      context.assertTrue(Compat.isRaining(world), "Thunder weather must rain");
      context.assertTrue(Compat.isThundering(world), "Thunder weather must thunder");
      state.setWeather(server, StartWeather.CLEAR);
      context.assertTrue(!Compat.isRaining(world), "Clear weather must stop rain");
      context.assertTrue(!Compat.isThundering(world), "Clear weather must stop thunder");
      state.setWeather(server, StartWeather.RAIN);
      context.assertTrue(Compat.isRaining(world), "Rain weather must rain");
      context.assertTrue(!Compat.isThundering(world), "Rain weather must not thunder");
      Compat.setDayTime(world, 0);
      Compat.setWeather(world, StartWeather.CLEAR);
      state.finish(server);
      context.assertTrue(!state.isPreparing(), "Finishing must leave preparation");
      context.assertTrue(
          Compat.dayTime(world) == StartTime.NOON.ticks(), "Finish must apply the start time");
      context.assertTrue(Compat.isRaining(world), "Finish must apply the weather");
    } finally {
      state.finish(server);
      Compat.setDayTime(world, originalTime);
      Compat.setWeatherParameters(world, 6000, 0, originalRaining, originalThundering);
    }
    context.succeed();
  }

  public void configDefaultsSeedANewSession(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    Preparation state = Preparation.of(server);
    long originalTime = Compat.dayTime(world);
    boolean originalRaining = Compat.isRaining(world);
    boolean originalThundering = Compat.isThundering(world);
    ModConfig config =
        new ModConfig(true, StartTime.SUNSET, StartWeather.RAIN, StarterKit.FARMER, false);
    state.begin(config.startTime(), config.weather(), config.starterKit(), config.startingCamp());
    try {
      context.assertTrue(state.isPreparing(), "Configured new world must start preparing");
      context.assertTrue(state.startTime() == StartTime.SUNSET, "Configured start time was lost");
      context.assertTrue(state.weather() == StartWeather.RAIN, "Configured weather was lost");
      context.assertTrue(state.kit() == StarterKit.FARMER, "Configured starter kit was lost");
      state.applyStartConditions(world);
      context.assertTrue(
          Compat.dayTime(world) == StartTime.SUNSET.ticks(), "Configured time did not apply");
      context.assertTrue(Compat.isRaining(world), "Configured rain did not apply");
      context.assertTrue(!Compat.isThundering(world), "Configured rain must not thunder");
    } finally {
      state.finish(server);
      Compat.setDayTime(world, originalTime);
      Compat.setWeatherParameters(world, 6000, 0, originalRaining, originalThundering);
    }
    context.succeed();
  }

  public void starterKitItemsReachThePlayer(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    ServerPlayer player = mockPlayer(context);
    player.getInventory().clearContent();
    StarterKitItems.give(player, StarterKit.BUILDER);
    for (StarterKit.ItemSpec spec : StarterKit.BUILDER.items()) {
      Item item = Compat.item(spec.itemId());
      int count = 0;
      for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
        ItemStack stack = player.getInventory().getItem(slot);
        if (stack.getItem() == item) {
          count += stack.getCount();
        }
      }
      context.assertTrue(
          count == spec.count(), "Kit item count mismatch for " + spec.itemId() + ": " + count);
    }
    ServerPlayer empty = mockPlayer(context);
    empty.getInventory().clearContent();
    StarterKitItems.give(empty, StarterKit.NONE);
    context.assertTrue(empty.getInventory().isEmpty(), "The none kit must give no items");
    context.succeed();
  }

  public void rulePresetsChangeRulesAndAllowEdits(GameTestHelper context) {
    MinecraftServer server = context.getLevel().getServer();
    try {
      RulePresets.apply(server, RulePreset.BUILDER);
      context.assertTrue(Compat.rule(server, WorldRule.KEEP_INVENTORY), "Builder keeps inventory");
      context.assertTrue(
          !Compat.rule(server, WorldRule.DO_MOB_GRIEFING), "Builder stops mob griefing");
      context.assertTrue(!Compat.rule(server, WorldRule.DO_FIRE_TICK), "Builder stops fire spread");
      context.assertTrue(Compat.rule(server, WorldRule.DISABLE_RAIDS), "Builder disables raids");
      Compat.setRule(server, WorldRule.KEEP_INVENTORY, false);
      context.assertTrue(
          !Compat.rule(server, WorldRule.KEEP_INVENTORY), "Rules stay editable after a preset");
      RulePresets.apply(server, RulePreset.CHALLENGING);
      context.assertTrue(
          !Compat.rule(server, WorldRule.NATURAL_REGENERATION), "Challenging stops regeneration");
      context.assertTrue(
          Compat.rule(server, WorldRule.DO_MOB_GRIEFING), "Challenging allows griefing");
      RulePresets.apply(server, RulePreset.DEFAULT);
      context.assertTrue(
          !Compat.rule(server, WorldRule.KEEP_INVENTORY), "Default preset restores keep inventory");
      context.assertTrue(
          Compat.rule(server, WorldRule.DO_MOB_GRIEFING), "Default preset restores mob griefing");
      context.assertTrue(
          Compat.rule(server, WorldRule.DO_FIRE_TICK), "Default preset restores fire spread");
      context.assertTrue(
          !Compat.rule(server, WorldRule.DISABLE_RAIDS), "Default preset restores raids");
    } finally {
      RulePresets.apply(server, RulePreset.DEFAULT);
    }
    context.succeed();
  }

  public void ingredientsUnlockCampRecipes(GameTestHelper context) {
    //? if >=26.4.1 {
    /*unlocksOnly(context, Items.WOOL.pick(DyeColor.WHITE), "bedroll", "supply_crate");
    unlocksOnly(context, Items.WOOL.pick(DyeColor.RED), "bedroll", "supply_crate");
    *///?} else {
    unlocksOnly(context, Items.WHITE_WOOL, "bedroll", "supply_crate");
    unlocksOnly(context, Items.RED_WOOL, "bedroll", "supply_crate");
    //?}
    unlocksOnly(context, Items.BIRCH_PLANKS, "supply_crate", "bedroll");
    unlocksOnly(context, Items.OAK_PLANKS, "supply_crate", "bedroll");
    context.succeed();
  }

  private static void unlocksOnly(
      GameTestHelper context, Item ingredient, String unlocked, String stillLocked) {
    ServerPlayer player = mockPlayer(context);
    try {
      context.assertTrue(
          !recipeKnown(player, unlocked), unlocked + " was already known");
      context.assertTrue(
          !recipeKnown(player, stillLocked),
          stillLocked + " was already known");
      player.getInventory().add(new ItemStack(ingredient));
      player.inventoryMenu.broadcastChanges();
      context.assertTrue(
          recipeKnown(player, unlocked), ingredient + " did not unlock " + unlocked);
      context.assertTrue(
          !recipeKnown(player, stillLocked),
          ingredient + " also unlocked " + stillLocked);
    } finally {
      context.getLevel().getServer().getPlayerList().remove(player);
    }
  }

  private static boolean recipeKnown(ServerPlayer player, String path) {
    //? if >=1.21.11 {
    /*return player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, Ids.of(path)));
    *///?} else {
    return player.getRecipeBook().contains(Ids.of(path));
    //?}
  }

  @SuppressWarnings("unchecked")
  private static void addFabricRegistrySyncChannel(Connection connection) {
    try {
      Class<?> holder = Class.forName("net.fabricmc.fabric.impl.networking.ChannelInfoHolder");
      if (holder.isInstance(connection)) {
        ((java.util.Collection<Object>)
                holder.getMethod("getPendingChannelsNames").invoke(connection))
            .add(Ids.of("fabric", "registry/sync/direct"));
      }
    } catch (ReflectiveOperationException ignored) {
      // Forge has no Fabric channel registry.
    }
  }

  private static ServerPlayer mockPlayer(GameTestHelper context) {
    //? if >=1.21 {
    return context.makeMockServerPlayerInLevel();
    //?} else {
    /*ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    ServerPlayer player =
        new ServerPlayer(
            server,
            world,
            new GameProfile(UUID.randomUUID(), "test-mock-player"));
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    addFabricRegistrySyncChannel(connection);
    new EmbeddedChannel(connection);
    server.getPlayerList().placeNewPlayer(connection, player);
    return player;
    *///?}
  }

  private static void fill(GameTestHelper context, int y0, int y1, Block block) {
    BlockPos min = context.absolutePos(new BlockPos(0, y0, 0));
    BlockPos max = context.absolutePos(new BlockPos(12, y1, 12));
    for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
      context.getLevel().setBlock(pos.immutable(), block.defaultBlockState(), 3);
    }
  }

  private static void floor(GameTestHelper context) {
    fill(context, 0, 0, Blocks.STONE);
    fill(context, 1, 4, Blocks.AIR);
  }

  public void campHoldsTheKitAndSetsTheRespawn(GameTestHelper context) {
    floor(context);
    ServerLevel world = context.getLevel();
    BlockPos origin = context.absolutePos(new BlockPos(6, 1, 6));
    var bedroll = Camp.build(world, origin, StarterKitItems.stacks(StarterKit.BUILDER));
    context.assertTrue(bedroll.isPresent(), "A camp needs level ground around the player");
    int crates = 0;
    int fires = 0;
    int bedrolls = 0;
    for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-5, 0, -5), origin.offset(5, 2, 5))) {
      var state = world.getBlockState(pos);
      if (state.is(ModBlocks.supplyCrate)) {
        crates++;
        var contents = (Container) world.getBlockEntity(pos);
        int planks = 0;
        for (int slot = 0; slot < contents.getContainerSize(); slot++) {
          if (contents.getItem(slot).getItem() == Items.COBBLESTONE) {
            planks += contents.getItem(slot).getCount();
          }
        }
        context.assertTrue(planks == 32, "The crate lost the cobblestone: " + planks);
      }
      if (state.is(Blocks.CAMPFIRE)) {
        fires++;
      }
      if (state.is(ModBlocks.bedroll)) {
        bedrolls++;
      }
    }
    context.assertTrue(
        crates == 1 && fires == 1 && bedrolls == 1, "Camp pieces: " + crates + fires + bedrolls);

    ServerPlayer player = mockPlayer(context);
    BedrollBlock.setRespawn(player, bedroll.get());
    context.assertTrue(bedroll.get().equals(Compat.respawnPosition(player)), "Respawn was not set");
    context.assertTrue(Compat.respawnForced(player), "Respawn at the bedroll was not forced");
    world.destroyBlock(bedroll.get(), false);
    context.assertTrue(
        Compat.respawnPosition(player) == null, "Breaking the bedroll left the respawn point");
    world.getServer().getPlayerList().remove(player);
    context.succeed();
  }

  public void campNeedsLevelGroundAndFallsBackToTheInventory(GameTestHelper context) {
    fill(context, 0, 12, Blocks.AIR);
    ServerLevel world = context.getLevel();
    BlockPos origin = context.absolutePos(new BlockPos(6, 12, 6));
    context.assertTrue(
        Camp.build(world, origin, StarterKitItems.stacks(StarterKit.BUILDER)).isEmpty(),
        "A camp was built with no ground to stand it on");
    Preparation state = new Preparation();
    state.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.BUILDER, true);
    ServerPlayer player = mockPlayer(context);
    player.setPos(origin.getX(), origin.getY(), origin.getZ());
    Optional<Component> kitNotice = state.deliverKit(player);
    context.assertTrue(
        kitNotice.isPresent()
            && kitNotice
                .get()
                .getString()
                .equals(
                    "There was no level, dry ground nearby for a camp. Your starter kit is in your inventory."),
        "Missing kit notice: " + kitNotice.map(Component::getString).orElse("none"));
    context.assertTrue(
        !player.getInventory().isEmpty(),
        "With no room for a camp the kit must reach the inventory");

    state.setKit(StarterKit.NONE);
    ServerPlayer withoutKit = mockPlayer(context);
    withoutKit.setPos(origin.getX(), origin.getY(), origin.getZ());
    Optional<Component> bareNotice = state.deliverKit(withoutKit);
    context.assertTrue(
        bareNotice.isPresent()
            && bareNotice
                .get()
                .getString()
                .equals("There was no level, dry ground nearby for a camp."),
        "Missing notice without a kit: " + bareNotice.map(Component::getString).orElse("none"));
    context.succeed();
  }

  public void kitGoesToTheCrateWithACampAndTheInventoryWithout(GameTestHelper context) {
    floor(context);
    ServerLevel world = context.getLevel();
    MinecraftServer server = world.getServer();
    BlockPos at = context.absolutePos(new BlockPos(6, 1, 6));
    Preparation state = new Preparation();
    state.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.TRAVELLER, true);
    ServerPlayer camper = mockPlayer(context);
    camper.setPos(at.getX(), at.getY(), at.getZ());
    Optional<Component> builtNotice = state.deliverKit(camper);
    context.assertTrue(builtNotice.isEmpty(), "A built camp must not warn");
    context.assertTrue(
        camper.blockPosition().equals(at),
        "The player moved even though the camp was at their level");
    context.assertTrue(
        camper.getInventory().isEmpty(), "The kit went to the inventory despite a camp");
    context.assertTrue(
        Compat.respawnPosition(camper) != null, "The camp did not set the respawn point");
    state.setCamp(false);
    ServerPlayer walker = mockPlayer(context);
    walker.setPos(at.getX(), at.getY(), at.getZ());
    Optional<Component> offNotice = state.deliverKit(walker);
    context.assertTrue(offNotice.isEmpty(), "A camp that is off must not warn");
    context.assertTrue(
        !walker.getInventory().isEmpty(), "Without a camp the kit must reach the inventory");
    context.assertTrue(
        Compat.respawnPosition(walker) == null, "No camp must not set a respawn point");
    context.succeed();
  }

  public void campBuildsOnTheFloorBeneathALeafCanopy(GameTestHelper context) {
    fill(context, 0, 0, Blocks.STONE);
    fill(context, 1, 10, Blocks.AIR);
    ServerLevel world = context.getLevel();
    BlockPos trunk = context.absolutePos(new BlockPos(6, 1, 6));
    for (int y = 0; y < 5; y++) {
      world.setBlock(trunk.above(y), Blocks.OAK_LOG.defaultBlockState(), 3);
    }
    for (int x = 5; x <= 7; x++) {
      for (int z = 5; z <= 7; z++) {
        world.setBlock(
            context.absolutePos(new BlockPos(x, 6, z)),
            Blocks.OAK_LEAVES.defaultBlockState(),
            3);
      }
    }
    BlockPos origin = context.absolutePos(new BlockPos(6, 7, 6));
    Preparation state = new Preparation();
    state.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.TRAVELLER, true);
    ServerPlayer player = mockPlayer(context);
    player.getInventory().clearContent();
    player.setPos(origin.getX(), origin.getY(), origin.getZ());
    Optional<Component> notice = state.deliverKit(player);
    context.assertTrue(notice.isEmpty(), "A camp beneath the canopy must not warn");
    BlockPos bedroll = Compat.respawnPosition(player);
    context.assertTrue(
        bedroll != null && bedroll.getY() == origin.getY() - 6,
        "The camp was not built on the floor beneath the canopy");
    context.assertTrue(
        Math.abs(player.getY() - (origin.getY() - 6)) < 0.01,
        "The player was left above the camp: " + player.getY());
    context.assertTrue(
        Math.abs(player.blockPosition().getX() - bedroll.getX())
                + Math.abs(player.blockPosition().getZ() - bedroll.getZ())
            <= 2,
        "The player was not moved beside the bedroll");
    context.assertTrue(player.fallDistance == 0.0, "The move started a fall");
    context.assertTrue(
        player.getInventory().isEmpty(), "The kit went to the inventory, not the crate");

    fill(context, 0, 12, Blocks.AIR);
    fill(context, 0, 0, Blocks.STONE);
    fill(context, 1, 10, Blocks.AIR);
    world.setBlock(
        context.absolutePos(new BlockPos(6, 6, 6)), Blocks.OAK_LOG.defaultBlockState(), 3);
    BlockPos branch = context.absolutePos(new BlockPos(6, 7, 6));
    Preparation branchState = new Preparation();
    branchState.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.TRAVELLER, true);
    ServerPlayer branchPlayer = mockPlayer(context);
    branchPlayer.getInventory().clearContent();
    branchPlayer.setPos(branch.getX(), branch.getY(), branch.getZ());
    Optional<Component> branchNotice = branchState.deliverKit(branchPlayer);
    context.assertTrue(branchNotice.isEmpty(), "A camp beneath an exposed branch must not warn");
    BlockPos branchBedroll = Compat.respawnPosition(branchPlayer);
    context.assertTrue(
        branchBedroll != null
            && branchBedroll.getY() == branch.getY() - 6
            && Math.abs(branchPlayer.getY() - (branch.getY() - 6)) < 0.01,
        "A camp beneath an exposed branch did not put the player on the floor");
    context.assertTrue(branchPlayer.fallDistance == 0.0, "The move from the branch started a fall");
    context.succeed();
  }

  public void treeStartMovesPlayerWithinTwoBlocks(GameTestHelper context) {
    fill(context, 0, 0, Blocks.STONE);
    fill(context, 1, 10, Blocks.AIR);
    ServerLevel world = context.getLevel();
    BlockPos trunk = context.absolutePos(new BlockPos(6, 1, 6));
    for (int y = 0; y < 3; y++) {
      world.setBlock(trunk.above(y), Blocks.OAK_LOG.defaultBlockState(), 3);
    }
    for (int x = 5; x <= 7; x++) {
      for (int z = 5; z <= 7; z++) {
        world.setBlock(
            context.absolutePos(new BlockPos(x, 4, z)),
            Blocks.OAK_LEAVES.defaultBlockState(),
            3);
      }
    }
    for (int x = 5; x <= 7; x++) {
      for (int z = 8; z <= 10; z++) {
        for (int y = 1; y <= 2; y++) {
          world.setBlock(
              context.absolutePos(new BlockPos(x, y, z)),
              Blocks.STONE.defaultBlockState(),
              3);
        }
      }
    }
    BlockPos treeOrigin = context.absolutePos(new BlockPos(6, 5, 6));
    Preparation treeState = new Preparation();
    treeState.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.BUILDER, true);
    ServerPlayer treePlayer = mockPlayer(context);
    try {
      treePlayer.getInventory().clearContent();
      treePlayer.setPos(treeOrigin.getX(), treeOrigin.getY(), treeOrigin.getZ());
      Optional<Component> treeNotice = treeState.deliverKit(treePlayer);
      context.assertTrue(treeNotice.isEmpty(), "A camp below a canopy must not warn");
      BlockPos treeBedroll = Compat.respawnPosition(treePlayer);
      context.assertTrue(
          treeBedroll != null && treeBedroll.getY() == treeOrigin.getY() - 2,
          "Expected the bedroll two blocks below the canopy: " + treeBedroll);
      context.assertTrue(
          Math.abs(treePlayer.getY() - treeBedroll.getY()) < 0.01,
          "The player stayed on the leaves: " + treePlayer.getY());
      context.assertTrue(
          Math.abs(treePlayer.blockPosition().getX() - treeBedroll.getX())
                  + Math.abs(treePlayer.blockPosition().getZ() - treeBedroll.getZ())
              <= 2,
          "The player was not moved beside the bedroll");
      context.assertTrue(treePlayer.fallDistance == 0.0, "The move started a fall");
      context.assertTrue(
          treePlayer.getInventory().isEmpty(), "The kit went to the inventory, not the crate");
    } finally {
      world.getServer().getPlayerList().remove(treePlayer);
    }

    fill(context, 0, 10, Blocks.AIR);
    fill(context, 0, 0, Blocks.STONE);
    for (int x = 5; x <= 7; x++) {
      for (int z = 5; z <= 7; z++) {
        for (int y = 1; y <= 2; y++) {
          world.setBlock(
              context.absolutePos(new BlockPos(x, y, z)),
              Blocks.STONE.defaultBlockState(),
              3);
        }
      }
    }
    BlockPos groundOrigin = context.absolutePos(new BlockPos(6, 3, 6));
    Preparation groundState = new Preparation();
    groundState.begin(StartTime.NOON, StartWeather.CLEAR, StarterKit.BUILDER, true);
    ServerPlayer groundPlayer = mockPlayer(context);
    try {
      groundPlayer.getInventory().clearContent();
      groundPlayer.setPos(groundOrigin.getX(), groundOrigin.getY(), groundOrigin.getZ());
      Optional<Component> groundNotice = groundState.deliverKit(groundPlayer);
      context.assertTrue(groundNotice.isEmpty(), "A camp on sloped ground must not warn");
      BlockPos groundBedroll = Compat.respawnPosition(groundPlayer);
      context.assertTrue(
          groundBedroll != null && groundBedroll.getY() == groundOrigin.getY() - 2,
          "Expected the bedroll two blocks below the player: " + groundBedroll);
      context.assertTrue(
          groundPlayer.blockPosition().equals(groundOrigin),
          "The player moved from ordinary ground: " + groundPlayer.blockPosition());
      context.assertTrue(
          groundPlayer.getInventory().isEmpty(), "The kit went to the inventory, not the crate");
    } finally {
      world.getServer().getPlayerList().remove(groundPlayer);
    }
    context.succeed();
  }

  //? if >=1.21.1 {
  public void vanillaClientIsRefusedWithAMessage(GameTestHelper context) {
    MinecraftServer server = context.getLevel().getServer();
    GameProfile profile = new GameProfile(UUID.randomUUID(), "vanilla-test-client");
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    EmbeddedChannel channel = new EmbeddedChannel(connection);
    try {
      ServerConfigurationPacketListenerImpl listener =
          new ServerConfigurationPacketListenerImpl(
              server, connection, CommonListenerCookie.createInitial(profile, false));
      listener.startConfiguration();
      listener.handlePong(new ServerboundPongPacket(0));
      context.assertTrue(
          connection.getDisconnectionDetails() != null,
          "A vanilla client was not refused during configuration");
      context.assertTrue(
          connection
              .getDisconnectionDetails()
              .reason()
              .getString()
              .equals(BeforeDayOne.CLIENT_REQUIRED.getString()),
          "Unexpected refusal message: "
              + connection.getDisconnectionDetails().reason().getString());
    } finally {
      if (channel.isOpen()) {
        channel.close();
      }
    }
    context.succeed();
  }
  //?}

  public void crateKeepsItemsThroughSaveAndMining(GameTestHelper context) {
    ServerLevel world = context.getLevel();
    BlockPos pos = context.absolutePos(new BlockPos(2, 1, 2));
    world.setBlock(pos, ModBlocks.supplyCrate.defaultBlockState(), 3);
    SupplyCrateBlockEntity crate = (SupplyCrateBlockEntity) world.getBlockEntity(pos);
    crate.setItem(3, new ItemStack(Items.BREAD, 5));
    SupplyCrateBlockEntity reloaded = new SupplyCrateBlockEntity(pos, world.getBlockState(pos));
    Compat.copyBlockEntityData(crate, reloaded, world);
    context.assertTrue(
        reloaded.getItem(3).getItem() == Items.BREAD && reloaded.getItem(3).getCount() == 5,
        "The crate lost its bread when saved");
    world.destroyBlock(pos, true);
    AABB around = new AABB(pos).inflate(2);
    context.assertTrue(
        world
                .getEntitiesOfClass(
                    ItemEntity.class, around, e -> e.getItem().getItem() == Items.BREAD)
                .size()
            == 1,
        "Mining the crate did not drop its bread");
    context.assertTrue(
        world
                .getEntitiesOfClass(
                    ItemEntity.class,
                    around,
                    e -> e.getItem().getItem() == ModBlocks.supplyCrateItem)
                .size()
            == 1,
        "Mining the crate did not drop the crate");
    context.succeed();
  }
}
