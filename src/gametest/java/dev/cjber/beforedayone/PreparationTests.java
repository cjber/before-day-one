package dev.cjber.beforedayone;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentStateManager;

public final class PreparationTests implements FabricGameTest {
  @GameTest(templateName = EMPTY_STRUCTURE)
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
      state.finish();
      rules.get(GameRules.KEEP_INVENTORY).set(original, server);
    }
    context.waitAndRun(
        3,
        () -> {
          context.assertTrue(world.getTime() > time, "World time stayed frozen after start");
          context.complete();
        });
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void savesPreparationAndCompletion(TestContext context) {
    var world = context.getWorld().getServer().getOverworld();
    var server = world.getServer();
    var storage = world.getPersistentStateManager();
    var directory = server.getSavePath(WorldSavePath.ROOT).resolve("data").toFile();
    var state = Preparation.load(storage);
    state.begin();
    storage.save();
    try {
      var disk = new PersistentStateManager(directory, server.getDataFixer());
      context.assertTrue(Preparation.load(disk).isPreparing(), "An unfinished session must reopen");
    } finally {
      state.finish();
      storage.save();
    }
    var disk = new PersistentStateManager(directory, server.getDataFixer());
    context.assertTrue(
        !Preparation.load(disk).isPreparing(), "A completed session must stay finished");
    context.complete();
  }
}
