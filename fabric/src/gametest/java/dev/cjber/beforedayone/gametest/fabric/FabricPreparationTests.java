package dev.cjber.beforedayone.gametest.fabric;

import dev.cjber.beforedayone.gametest.PreparationTests;
import net.minecraft.gametest.framework.GameTestHelper;

public final class FabricPreparationTests {
  private final PreparationTests test = new PreparationTests();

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

  //? if >=1.21.1 && <1.21.11 {
  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
  public void vanillaClientIsRefusedWithAMessage(GameTestHelper helper) {
    test.vanillaClientIsRefusedWithAMessage(helper);
  }
  //?}
}
