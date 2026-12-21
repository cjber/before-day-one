package dev.cjber.beforedayone.gametest.neoforge;

import dev.cjber.beforedayone.gametest.PreparationTests;
import net.minecraft.gametest.framework.GameTestHelper;

public final class NeoForgePreparationTests {
  private final PreparationTests test = new PreparationTests();

  public void frozenWorldAcceptsRulesThenResumes(GameTestHelper helper) {
    test.frozenWorldAcceptsRulesThenResumes(helper);
  }

  public void savesPreparationAndCompletion(GameTestHelper helper) {
    test.savesPreparationAndCompletion(helper);
  }

  public void startConditionsApplyToWorld(GameTestHelper helper) {
    test.startConditionsApplyToWorld(helper);
  }

  public void configDefaultsSeedANewSession(GameTestHelper helper) {
    test.configDefaultsSeedANewSession(helper);
  }

  public void starterKitItemsReachThePlayer(GameTestHelper helper) {
    test.starterKitItemsReachThePlayer(helper);
  }

  public void ingredientsUnlockCampRecipes(GameTestHelper helper) {
    test.ingredientsUnlockCampRecipes(helper);
  }

  public void rulePresetsChangeRulesAndAllowEdits(GameTestHelper helper) {
    test.rulePresetsChangeRulesAndAllowEdits(helper);
  }

  public void campHoldsTheKitAndSetsTheRespawn(GameTestHelper helper) {
    test.campHoldsTheKitAndSetsTheRespawn(helper);
  }

  public void campNeedsLevelGroundAndFallsBackToTheInventory(GameTestHelper helper) {
    test.campNeedsLevelGroundAndFallsBackToTheInventory(helper);
  }

  public void kitGoesToTheCrateWithACampAndTheInventoryWithout(GameTestHelper helper) {
    test.kitGoesToTheCrateWithACampAndTheInventoryWithout(helper);
  }

  public void crateKeepsItemsThroughSaveAndMining(GameTestHelper helper) {
    test.crateKeepsItemsThroughSaveAndMining(helper);
  }
}
