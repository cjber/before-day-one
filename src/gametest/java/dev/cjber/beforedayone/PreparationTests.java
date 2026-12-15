package dev.cjber.beforedayone;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.world.GameRules;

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
            world.tick(() -> false);
            context.assertTrue(world.getTime() == time, "World time changed during setup");
            var edited = rules.copy();
            edited.get(GameRules.KEEP_INVENTORY).set(!original, null);
            rules.setAllValues(edited, server);
            context.assertTrue(rules.getBoolean(GameRules.KEEP_INVENTORY) != original, "Rule edit was lost");
        } finally {
            state.finish();
            rules.get(GameRules.KEEP_INVENTORY).set(original, server);
        }
        context.waitAndRun(3, () -> {
            context.assertTrue(world.getTime() > time, "World time stayed frozen after start");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void savesPreparationAndCompletion(TestContext context) {
        var state = new Preparation();
        state.begin();
        var restored = Preparation.read(state.writeNbt(new NbtCompound()));
        context.assertTrue(restored.isPreparing(), "An unfinished session must reopen");
        restored.finish();
        context.assertTrue(!Preparation.read(restored.writeNbt(new NbtCompound())).isPreparing(),
                "A completed session must stay finished");
        context.complete();
    }
}
