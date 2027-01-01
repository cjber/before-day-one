package dev.cjber.beforedayone.gametest.neoforge;

import dev.cjber.beforedayone.gametest.PreparationTests;
import net.minecraft.gametest.framework.GameTestHelper;

@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
public final class NeoForgePreparationTests {
  private final PreparationTests test = new PreparationTests();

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
  public void vanillaClientIsRefusedWithAMessage(GameTestHelper helper) {
    test.vanillaClientIsRefusedWithAMessage(helper);
  }
}
