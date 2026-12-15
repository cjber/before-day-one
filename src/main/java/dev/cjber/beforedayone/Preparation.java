package dev.cjber.beforedayone;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public final class Preparation extends PersistentState {
    private static final String SAVE_KEY = "beforedayone";
    // Only the local server writes this flag. Its client reads it to open the setup screen.
    private volatile boolean preparing;

    public static Preparation of(MinecraftServer server) {
        return ((Session) server).beforedayone$getPreparation();
    }

    public static Preparation load(ServerWorld overworld) {
        return overworld.getPersistentStateManager().getOrCreate(
                Preparation::read, Preparation::new, SAVE_KEY);
    }

    static Preparation read(NbtCompound tag) {
        Preparation state = new Preparation();
        state.preparing = tag.getBoolean("Preparing");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound tag) {
        tag.putBoolean("Preparing", preparing);
        return tag;
    }

    public boolean isPreparing() {
        return preparing;
    }

    public void begin() {
        preparing = true;
        markDirty();
    }

    public void finish() {
        preparing = false;
        markDirty();
    }

    public interface Session {
        Preparation beforedayone$getPreparation();
    }
}
