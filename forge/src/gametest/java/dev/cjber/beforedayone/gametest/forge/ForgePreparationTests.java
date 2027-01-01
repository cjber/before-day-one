package dev.cjber.beforedayone.gametest.forge;

import com.mojang.authlib.GameProfile;
import dev.cjber.beforedayone.BeforeDayOne;
import dev.cjber.beforedayone.gametest.PreparationTests;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraftforge.network.NetworkHooks;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ForgePreparationTests {
  private final PreparationTests test = new PreparationTests();

  private static Connection loginConnection(
      MinecraftServer server, GameProfile profile, String hostName) {
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    EmbeddedChannel channel = new EmbeddedChannel(connection);
    ServerLoginPacketListenerImpl login = new ServerLoginPacketListenerImpl(server, connection);
    login.gameProfile = profile;
    connection.setListener(login);
    FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
    buf.writeVarInt(SharedConstants.getProtocolVersion());
    buf.writeUtf(hostName);
    buf.writeShort(25565);
    buf.writeVarInt(ConnectionProtocol.LOGIN.getId());
    NetworkHooks.registerServerLoginChannel(connection, new ClientIntentionPacket(buf));
    NetworkHooks.tickNegotiation(login, connection, null);
    return connection;
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void frozenWorldAcceptsRulesThenResumes(GameTestHelper helper) {
    test.frozenWorldAcceptsRulesThenResumes(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void savesPreparationAndCompletion(GameTestHelper helper) {
    test.savesPreparationAndCompletion(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void startConditionsApplyToWorld(GameTestHelper helper) {
    test.startConditionsApplyToWorld(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void configDefaultsSeedANewSession(GameTestHelper helper) {
    test.configDefaultsSeedANewSession(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void starterKitItemsReachThePlayer(GameTestHelper helper) {
    test.starterKitItemsReachThePlayer(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ingredientsUnlockCampRecipes(GameTestHelper helper) {
    test.ingredientsUnlockCampRecipes(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void rulePresetsChangeRulesAndAllowEdits(GameTestHelper helper) {
    test.rulePresetsChangeRulesAndAllowEdits(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void campHoldsTheKitAndSetsTheRespawn(GameTestHelper helper) {
    test.campHoldsTheKitAndSetsTheRespawn(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void campNeedsLevelGroundAndFallsBackToTheInventory(GameTestHelper helper) {
    test.campNeedsLevelGroundAndFallsBackToTheInventory(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void kitGoesToTheCrateWithACampAndTheInventoryWithout(GameTestHelper helper) {
    test.kitGoesToTheCrateWithACampAndTheInventoryWithout(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void crateKeepsItemsThroughSaveAndMining(GameTestHelper helper) {
    test.crateKeepsItemsThroughSaveAndMining(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void campBuildsOnTheFloorBeneathALeafCanopy(GameTestHelper helper) {
    test.campBuildsOnTheFloorBeneathALeafCanopy(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void treeStartMovesPlayerWithinTwoBlocks(GameTestHelper helper) {
    test.treeStartMovesPlayerWithinTwoBlocks(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void vanillaClientIsRefusedWithAMessage(GameTestHelper context) {
    MinecraftServer server = context.getLevel().getServer();
    GameProfile profile = new GameProfile(UUID.randomUUID(), "vanilla-test-client");
    Connection vanilla = loginConnection(server, profile, "localhost\0NONE");
    try {
      context.assertTrue(
          vanilla.getDisconnectedReason() != null, "A vanilla client was not refused during login");
      context.assertTrue(
          vanilla
              .getDisconnectedReason()
              .getString()
              .equals(BeforeDayOne.CLIENT_REQUIRED.getString()),
          "Unexpected refusal message: " + vanilla.getDisconnectedReason().getString());
    } finally {
      if (vanilla.isConnected()) {
        vanilla.disconnect(BeforeDayOne.CLIENT_REQUIRED);
      }
    }

    GameProfile moddedProfile = new GameProfile(UUID.randomUUID(), "modded-test-client");
    Connection modded = loginConnection(server, moddedProfile, "localhost\0FML3");
    try {
      context.assertTrue(
          modded.getDisconnectedReason() == null,
          "A client with the loader and the mod was refused");
    } finally {
      if (modded.isConnected()) {
        modded.disconnect(BeforeDayOne.CLIENT_REQUIRED);
      }
    }
    context.succeed();
  }
}
