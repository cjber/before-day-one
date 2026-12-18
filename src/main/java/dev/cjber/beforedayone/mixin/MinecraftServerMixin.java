package dev.cjber.beforedayone.mixin;

import dev.cjber.beforedayone.ModConfig;
import dev.cjber.beforedayone.ModConfigFile;
import dev.cjber.beforedayone.Preparation;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.ServerWorldProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin implements Preparation.Session {
  @Unique private volatile Preparation beforedayone$state = new Preparation();

  // Fabric API has no hook for a new integrated world's spawn setup or session load.
  @Inject(method = "setupSpawn", at = @At("RETURN"))
  private static void beforedayone$prepareNewWorld(
      ServerWorld world,
      ServerWorldProperties properties,
      boolean bonusChest,
      boolean debugWorld,
      CallbackInfo ci) {
    if (world.getServer().isSingleplayer()
        && properties.getGameMode() == GameMode.SURVIVAL
        && !debugWorld) {
      Path configPath = FabricLoader.getInstance().getConfigDir().resolve(ModConfigFile.FILE_NAME);
      ModConfig config = ModConfigFile.load(configPath);
      if (!config.prepareNewWorlds()) {
        return;
      }
      Preparation state = Preparation.load(world.getPersistentStateManager());
      state.begin(config.startTime(), config.weather(), config.starterKit(), config.startingCamp());
      state.applyStartConditions(world);
    }
  }

  @Inject(method = "loadWorld", at = @At("RETURN"))
  private void beforedayone$loadSession(CallbackInfo ci) {
    MinecraftServer server = (MinecraftServer) (Object) this;
    if (server.isSingleplayer()) {
      beforedayone$state = Preparation.load(server.getOverworld().getPersistentStateManager());
      if (beforedayone$state.isPreparing()) {
        beforedayone$state.applyStartConditions(server.getOverworld());
      }
    }
  }

  @Override
  public Preparation beforedayone$getPreparation() {
    return beforedayone$state;
  }
}
