package dev.cjber.beforedayone.gametest.fabric;

import dev.cjber.beforedayone.gametest.PreparationTests;
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21 {
import dev.cjber.beforedayone.fabric.FabricEntrypoint;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}
//? if <1.21 {
/*import com.mojang.authlib.GameProfile;
import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.Ids;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.fabricmc.fabric.impl.networking.ChannelInfoHolder;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
*///?}

public final class FabricPreparationTests {
  private final PreparationTests test = new PreparationTests();

  //? if >=1.21 {
  // A channel Fabric API no longer declares would refuse every client, with or without the mod.
  private static void assertSyncChannelMatchesFabric(GameTestHelper helper) {
    //? if >=1.21.11 {
    /*String payload = "net.fabricmc.fabric.impl.registry.sync.packet.RegistrySyncPayload";
    *///?} else {
    String payload =
        "net.fabricmc.fabric.impl.registry.sync.packet.DirectRegistryPacketHandler$Payload";
    //?}
    try {
      var type = (CustomPacketPayload.Type<?>) Class.forName(payload).getField("ID").get(null);
      helper.assertTrue(
          type.id().toString().equals("fabric:" + FabricEntrypoint.SYNC_CHANNEL),
          "Fabric API syncs registries on " + type.id());
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }
  //?}

  //? if <1.21 {
  /*private static void refuseVanillaClient(GameTestHelper context) {
    MinecraftServer server = context.getLevel().getServer();
    GameProfile profile = new GameProfile(UUID.randomUUID(), "vanilla-test-client");
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    EmbeddedChannel channel = new EmbeddedChannel(connection);
    try {
      ServerPlayer player = new ServerPlayer(server, context.getLevel(), profile);
      server.getPlayerList().placeNewPlayer(connection, player);
      context.assertTrue(
          connection.getDisconnectedReason() != null,
          "A vanilla client was not refused during play setup");
      context.assertTrue(
          connection
              .getDisconnectedReason()
              .getString()
              .equals(BeforeDayOne.CLIENT_REQUIRED.getString()),
          "Unexpected refusal message: " + connection.getDisconnectedReason().getString());
    } finally {
      if (channel.isOpen()) {
        channel.close();
      }
    }

    GameProfile moddedProfile = new GameProfile(UUID.randomUUID(), "modded-test-client");
    Connection moddedConnection = new Connection(PacketFlow.SERVERBOUND);
    EmbeddedChannel moddedChannel = new EmbeddedChannel(moddedConnection);
    try {
      ((ChannelInfoHolder) moddedConnection)
          .getPendingChannelsNames()
          .add(Ids.of("fabric", "registry/sync/direct"));
      ServerPlayer modded = new ServerPlayer(server, context.getLevel(), moddedProfile);
      server.getPlayerList().placeNewPlayer(moddedConnection, modded);
      context.assertTrue(
          moddedConnection.getDisconnectedReason() == null,
          "A client with the loader and the mod was refused");
    } finally {
      if (moddedChannel.isOpen()) {
        moddedChannel.close();
      }
    }
    context.succeed();
  }
  *///?}

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void frozenWorldAcceptsRulesThenResumes(GameTestHelper helper) {
    test.frozenWorldAcceptsRulesThenResumes(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void savesPreparationAndCompletion(GameTestHelper helper) {
    test.savesPreparationAndCompletion(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void startConditionsApplyToWorld(GameTestHelper helper) {
    test.startConditionsApplyToWorld(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void configDefaultsSeedANewSession(GameTestHelper helper) {
    test.configDefaultsSeedANewSession(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void starterKitItemsReachThePlayer(GameTestHelper helper) {
    test.starterKitItemsReachThePlayer(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void ingredientsUnlockCampRecipes(GameTestHelper helper) {
    test.ingredientsUnlockCampRecipes(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void rulePresetsChangeRulesAndAllowEdits(GameTestHelper helper) {
    test.rulePresetsChangeRulesAndAllowEdits(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void campHoldsTheKitAndSetsTheRespawn(GameTestHelper helper) {
    test.campHoldsTheKitAndSetsTheRespawn(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void campNeedsLevelGroundAndFallsBackToTheInventory(GameTestHelper helper) {
    test.campNeedsLevelGroundAndFallsBackToTheInventory(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void kitGoesToTheCrateWithACampAndTheInventoryWithout(GameTestHelper helper) {
    test.kitGoesToTheCrateWithACampAndTheInventoryWithout(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void crateKeepsItemsThroughSaveAndMining(GameTestHelper helper) {
    test.crateKeepsItemsThroughSaveAndMining(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void campBuildsOnTheFloorBeneathALeafCanopy(GameTestHelper helper) {
    test.campBuildsOnTheFloorBeneathALeafCanopy(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void treeStartMovesPlayerWithinTwoBlocks(GameTestHelper helper) {
    test.treeStartMovesPlayerWithinTwoBlocks(helper);
  }

  //? if >=1.21.11 {
  /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "beforedayone_test:default")
  *///?} else {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  //?}
  public void vanillaClientIsRefusedWithAMessage(GameTestHelper helper) {
    //? if <1.21 {
    /*refuseVanillaClient(helper);
    *///?} else {
    assertSyncChannelMatchesFabric(helper);
    test.vanillaClientIsRefusedWithAMessage(helper);
    //?}
  }
}
