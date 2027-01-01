package dev.cjber.beforedayone.gametest.neoforge;

import com.mojang.serialization.MapCodec;
import dev.cjber.beforedayone.Ids;
import dev.cjber.beforedayone.gametest.PreparationTests;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("beforedayone_test")
public final class NeoForgeGameTests {
  public NeoForgeGameTests(IEventBus modBus) {
    modBus.addListener(this::onRegisterGameTests);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    Holder environment =
        event.registerEnvironment(
            Ids.of("beforedayone_test", "default"), new TestEnvironmentDefinition.AllOf());
    PreparationTests test = new PreparationTests();
    register(
        event,
        environment,
        "frozen_world_accepts_rules_then_resumes",
        test::frozenWorldAcceptsRulesThenResumes);
    register(
        event,
        environment,
        "saves_preparation_and_completion",
        test::savesPreparationAndCompletion);
    register(
        event, environment, "start_conditions_apply_to_world", test::startConditionsApplyToWorld);
    register(
        event,
        environment,
        "config_defaults_seed_a_new_session",
        test::configDefaultsSeedANewSession);
    register(
        event,
        environment,
        "starter_kit_items_reach_the_player",
        test::starterKitItemsReachThePlayer);
    register(
        event, environment, "ingredients_unlock_camp_recipes", test::ingredientsUnlockCampRecipes);
    register(
        event,
        environment,
        "rule_presets_change_rules_and_allow_edits",
        test::rulePresetsChangeRulesAndAllowEdits);
    register(
        event,
        environment,
        "camp_holds_the_kit_and_sets_the_respawn",
        test::campHoldsTheKitAndSetsTheRespawn);
    register(
        event,
        environment,
        "camp_needs_level_ground_and_falls_back_to_the_inventory",
        test::campNeedsLevelGroundAndFallsBackToTheInventory);
    register(
        event,
        environment,
        "kit_goes_to_the_crate_with_a_camp_and_the_inventory_without",
        test::kitGoesToTheCrateWithACampAndTheInventoryWithout);
    register(
        event,
        environment,
        "crate_keeps_items_through_save_and_mining",
        test::crateKeepsItemsThroughSaveAndMining);
    register(
        event,
        environment,
        "camp_builds_on_the_floor_beneath_a_leaf_canopy",
        test::campBuildsOnTheFloorBeneathALeafCanopy);
    register(
        event,
        environment,
        "tree_start_moves_player_within_two_blocks",
        test::treeStartMovesPlayerWithinTwoBlocks);
    register(
        event,
        environment,
        "vanilla_client_is_refused_with_a_message",
        test::vanillaClientIsRefusedWithAMessage);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void register(
      RegisterGameTestsEvent event,
      Holder environment,
      String path,
      Consumer<GameTestHelper> body) {
    TestData data =
        new TestData(environment, Ids.of("minecraft", "empty"), 100, 0, true, Rotation.NONE);
    event.registerTest(
        Ids.of("beforedayone_test", path), testData -> new MethodGameTest(testData, body), data);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static final class MethodGameTest extends GameTestInstance {
    private final Consumer<GameTestHelper> body;

    private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
      super(data);
      this.body = body;
    }

    @Override
    public void run(GameTestHelper helper) {
      body.accept(helper);
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
      return FunctionGameTestInstance.CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
      return Component.literal("Before Day One game test");
    }
  }
}
