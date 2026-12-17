package dev.cjber.beforedayone.capture;

import dev.cjber.beforedayone.ModMenuIntegration;
import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted client capture mode used by scripts/capture.sh. It runs only when BEFORE_DAYONE_CAPTURE
 * is set and lives in the test-only capture source set, outside the published jar.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("beforedayone-capture");
  private static final String WORLD_DIRECTORY = "bd-capture";
  private static final long SEED = 20261216L;
  private static final int STATE_TIMEOUT = 2400;
  private static final double EYE_HEIGHT = 1.62;
  private static final Map<Long, Integer> HEIGHT_CACHE = new HashMap<>();

  private record Viewpoint(double x, double y, double z, float yaw, float pitch) {}

  private static boolean enabled;
  private static int state;
  private static int ticks;
  private static int shotTicks;
  private static File pendingFile;
  private static String pendingName;
  private static boolean timeClicked;

  public CaptureClient() {}

  @Override
  public void onInitializeClient() {
    enabled = System.getenv("BEFORE_DAYONE_CAPTURE") != null;
    if (enabled) {
      ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
    }
  }

  private static void tick(MinecraftClient client) {
    if (!enabled || state == 16) {
      return;
    }
    ticks++;
    if (ticks > STATE_TIMEOUT) {
      fail(client, "Timed out in capture state " + state);
      return;
    }
    if (client.player != null && client.world != null && state >= 1 && state <= 19) {
      client.options.tutorialStep = TutorialStep.NONE;
      client.getTutorialManager().setStep(TutorialStep.NONE);
      client.getToastManager().clear();
    }
    switch (state) {
      case 0 -> tickCreateWorld(client);
      case 1 -> tickWaitForPreparation(client);
      case 2 -> {
        if (ticks < 120) {
          return;
        }
        clearOverlays(client);
        if (pressKey(client, "beforedayone.starting")) {
          go(3);
        }
      }
      case 3 -> tickStartingConditions(client);
      case 4 -> {
        if (!screenshotReady(client)) {
          return;
        }
        if (pressKey(client, "gui.done")) {
          go(5);
        }
      }
      case 5 -> {
        if (ticks < 3) {
          return;
        }
        if (pressKey(client, "beforedayone.kit")) {
          go(6);
        }
      }
      case 6 -> tickStarterKit(client);
      case 7 -> {
        if (!screenshotReady(client)) {
          return;
        }
        if (pressKey(client, "gui.done")) {
          go(8);
        }
      }
      case 8 -> {
        if (ticks < 3) {
          return;
        }
        if (pressKey(client, "beforedayone.presets")) {
          go(9);
        }
      }
      case 9 -> tickRulePresets(client);
      case 10 -> {
        if (!screenshotReady(client)) {
          return;
        }
        if (pressKey(client, "gui.done")) {
          go(11);
        }
      }
      case 11 -> {
        if (ticks < 10) {
          return;
        }
        clearOverlays(client);
        beginScreenshot(client, "preparation");
        go(12);
      }
      case 12 -> {
        if (!screenshotReady(client)) {
          return;
        }
        client.setScreen(ModMenuIntegration.configScreen(client.currentScreen));
        go(17);
      }
      case 13 -> tickDayOne(client);
      case 14 -> {
        if (!screenshotReady(client)) {
          return;
        }
        go(15);
      }
      case 15 -> {
        if (ticks >= 20) {
          LOGGER.info("Before Day One screenshots captured");
          state = 16;
          client.scheduleStop();
        }
      }
      case 17 -> tickConfig(client);
      case 18 -> {
        if (!screenshotReady(client)) {
          return;
        }
        if (pressKey(client, "gui.done")) {
          go(19);
        }
      }
      case 19 -> {
        if (ticks < 10) {
          return;
        }
        if (pressKey(client, "beforedayone.start")) {
          go(13);
        }
      }
      default -> {}
    }
  }

  private static void tickCreateWorld(MinecraftClient client) {
    if (ticks == 25) {
      client.getWindow().setWindowedSize(1600, 900);
      client.options.tutorialStep = TutorialStep.NONE;
      client.getTutorialManager().setStep(TutorialStep.NONE);
      client.options.hudHidden = true;
      client.options.debugEnabled = false;
      client.options.pauseOnLostFocus = false;
      client.options.getViewDistance().setValue(10);
    }
    if (ticks > 60
        && client.currentScreen != null
        && client.getOverlay() == null
        && client.world == null) {
      try {
        client
            .createIntegratedServerLoader()
            .createAndStart(
                WORLD_DIRECTORY,
                new LevelInfo(
                    "Before Day One Capture",
                    GameMode.SURVIVAL,
                    false,
                    Difficulty.NORMAL,
                    false,
                    new GameRules(),
                    DataConfiguration.SAFE_MODE),
                new GeneratorOptions(SEED, true, false),
                CaptureClient::defaultDimensions);
        go(1);
      } catch (RuntimeException exception) {
        LOGGER.error("Capture world could not be created", exception);
        fail(client, "Could not create the capture world");
      }
    }
  }

  private static void tickWaitForPreparation(MinecraftClient client) {
    if (client.player == null || client.world == null || client.getServer() == null) {
      return;
    }
    client.options.pauseOnLostFocus = false;
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    client.options.hudHidden = true;
    client.options.debugEnabled = false;
    client.getToastManager().clear();
    if (ticks >= 80 && hasButton(client, "beforedayone.start")) {
      IntegratedServer server = client.getServer();
      server.executeSync(() -> setupViewpoint(server));
      go(2);
    }
  }

  private static void tickStartingConditions(MinecraftClient client) {
    if (!timeClicked && ticks >= 5) {
      String morning =
          Text.translatable(
                  "beforedayone.time.button", Text.translatable("beforedayone.time.morning"))
              .getString();
      if (!pressText(client, morning)) {
        return;
      }
      timeClicked = true;
      LOGGER.info("Selected Noon for starting conditions");
    }
    if (ticks < 25) {
      return;
    }
    clearOverlays(client);
    beginScreenshot(client, "starting-conditions");
    go(4);
  }

  private static void tickStarterKit(MinecraftClient client) {
    if (ticks == 5) {
      if (!pressKey(client, "beforedayone.kit.traveller")) {
        return;
      }
    }
    if (ticks < 20) {
      return;
    }
    clearOverlays(client);
    beginScreenshot(client, "starter-kit");
    go(7);
  }

  private static void tickRulePresets(MinecraftClient client) {
    if (ticks == 5) {
      if (!pressKey(client, "beforedayone.preset.builder")) {
        return;
      }
    }
    if (ticks < 20) {
      return;
    }
    clearOverlays(client);
    beginScreenshot(client, "rule-presets");
    go(10);
  }

  private static void tickConfig(MinecraftClient client) {
    if (ticks == 5) {
      String timeKey =
          Text.translatable(
                  "beforedayone.config.time", Text.translatable("beforedayone.time.morning"))
              .getString();
      if (!pressText(client, timeKey)) {
        return;
      }
      LOGGER.info("Set default start time to Noon");
      return;
    }
    if (ticks == 10) {
      String kitKey =
          Text.translatable("beforedayone.config.kit", Text.translatable("beforedayone.kit.none"))
              .getString();
      if (!pressText(client, kitKey)) {
        return;
      }
      LOGGER.info("Set default starter kit to Traveller kit");
      return;
    }
    if (ticks < 20) {
      return;
    }
    clearOverlays(client);
    beginScreenshot(client, "settings");
    go(18);
  }

  private static void tickDayOne(MinecraftClient client) {
    if (client.currentScreen != null || client.player == null || client.world == null) {
      ticks = 0;
      return;
    }
    client.options.hudHidden = false;
    client.options.debugEnabled = false;
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    if (ticks < 100) {
      return;
    }
    clearOverlays(client);
    beginScreenshot(client, "day-one");
    go(14);
  }

  private static DimensionOptionsRegistryHolder defaultDimensions(
      DynamicRegistryManager registries) {
    Registry<WorldPreset> presets = registries.get(RegistryKeys.WORLD_PRESET);
    return presets.getOrThrow(WorldPresets.DEFAULT).createDimensionsRegistryHolder();
  }

  private static void setupViewpoint(IntegratedServer server) {
    ServerWorld world = server.getOverworld();
    Viewpoint view = findViewpoint(world);
    int chunkX = ((int) Math.floor(view.x())) >> 4;
    int chunkZ = ((int) Math.floor(view.z())) >> 4;
    for (int dx = -2; dx <= 2; dx++) {
      for (int dz = -2; dz <= 2; dz++) {
        world.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
    execute(
        server,
        String.format(
            Locale.ROOT,
            "tp @a %.2f %.2f %.2f %.2f %.2f",
            view.x(),
            view.y(),
            view.z(),
            view.yaw(),
            view.pitch()));
    LOGGER.info(
        "Framed viewpoint at {},{},{} facing yaw {} pitch {}",
        view.x(),
        view.y(),
        view.z(),
        view.yaw(),
        view.pitch());
  }

  private static Viewpoint findViewpoint(ServerWorld world) {
    HEIGHT_CACHE.clear();
    BlockPos center = locateOpenBiome(world);
    int centerTop = surfaceY(world, center.getX(), center.getZ());
    Viewpoint best = null;
    double bestScore = Double.NEGATIVE_INFINITY;
    int radius = 40;
    for (int dx = -radius; dx <= radius; dx += 4) {
      for (int dz = -radius; dz <= radius; dz += 4) {
        int x = center.getX() + dx;
        int z = center.getZ() + dz;
        int top = surfaceY(world, x, z);
        if (!isStandable(world, x, top, z)) {
          continue;
        }
        double eyeY = top + EYE_HEIGHT;
        for (int i = 0; i < 16; i++) {
          double angle = i * Math.PI * 2.0 / 16.0;
          double ux = Math.cos(angle);
          double uz = Math.sin(angle);
          int clear = 0;
          double surfaceSum = 0.0;
          for (int step = 1; step <= 16; step++) {
            int sx = (int) Math.floor(x + 0.5 + ux * step * 3.0);
            int sz = (int) Math.floor(z + 0.5 + uz * step * 3.0);
            int surface = surfaceY(world, sx, sz);
            if (surface <= eyeY) {
              clear++;
            }
            surfaceSum += surface;
          }
          double lookDown = eyeY - surfaceSum / 16.0;
          double score =
              clear * 100.0
                  + Math.min(lookDown, 10.0) * 2.0
                  + (top - centerTop) * 0.7
                  - Math.hypot(dx, dz) * 0.08;
          if (score > bestScore) {
            bestScore = score;
            float yaw = (float) Math.toDegrees(Math.atan2(-ux, uz));
            best = new Viewpoint(x + 0.5, top, z + 0.5, yaw, 4.0f);
          }
        }
      }
    }
    if (best == null) {
      LOGGER.warn("No standable viewpoint found; using biome point");
      return new Viewpoint(center.getX() + 0.5, centerTop, center.getZ() + 0.5, 0.0f, 4.0f);
    }
    return best;
  }

  private static BlockPos locateOpenBiome(ServerWorld world) {
    BlockPos origin = world.getSpawnPos();
    RegistryKey<Biome> plains =
        RegistryKey.of(RegistryKeys.BIOME, new Identifier("minecraft", "plains"));
    RegistryKey<Biome> sunflower =
        RegistryKey.of(RegistryKeys.BIOME, new Identifier("minecraft", "sunflower_plains"));
    RegistryKey<Biome> meadow =
        RegistryKey.of(RegistryKeys.BIOME, new Identifier("minecraft", "meadow"));
    var result =
        world.locateBiome(
            entry ->
                entry.matchesKey(plains) || entry.matchesKey(sunflower) || entry.matchesKey(meadow),
            origin,
            1024,
            32,
            64);
    if (result != null) {
      BlockPos found = result.getFirst();
      LOGGER.info("Located open biome at {}, {}", found.getX(), found.getZ());
      return found;
    }
    LOGGER.warn("No open biome found within 1024 blocks of spawn; using spawn");
    return origin;
  }

  private static int surfaceY(ServerWorld world, int x, int z) {
    long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    Integer cached = HEIGHT_CACHE.get(key);
    if (cached != null) {
      return cached;
    }
    world.getChunk(x >> 4, z >> 4);
    int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
    HEIGHT_CACHE.put(key, top);
    return top;
  }

  private static boolean isStandable(ServerWorld world, int x, int top, int z) {
    BlockPos ground = new BlockPos(x, top - 1, z);
    BlockPos feet = new BlockPos(x, top, z);
    BlockPos head = feet.up();
    BlockState below = world.getBlockState(ground);
    if (below.isAir()
        || !below.getFluidState().isEmpty()
        || below.isIn(BlockTags.LEAVES)
        || below.isIn(BlockTags.LOGS)
        || !below.isSolidBlock(world, ground)) {
      return false;
    }
    BlockState feetState = world.getBlockState(feet);
    BlockState headState = world.getBlockState(head);
    return feetState.getFluidState().isEmpty()
        && headState.getFluidState().isEmpty()
        && feetState.getCollisionShape(world, feet).isEmpty()
        && headState.getCollisionShape(world, head).isEmpty();
  }

  private static void execute(IntegratedServer server, String command) {
    ServerCommandSource source = server.getCommandSource().withLevel(4).withSilent();
    server.getCommandManager().executeWithPrefix(source, command);
  }

  private static void go(int next) {
    state = next;
    ticks = 0;
    timeClicked = false;
  }

  private static void clearOverlays(MinecraftClient client) {
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    client.getToastManager().clear();
    if (client.inGameHud != null) {
      client.inGameHud.getChatHud().clear(true);
    }
  }

  private static boolean hasButton(MinecraftClient client, String translationKey) {
    return findButton(client, Text.translatable(translationKey).getString()) != null;
  }

  private static boolean pressKey(MinecraftClient client, String translationKey) {
    return pressText(client, Text.translatable(translationKey).getString());
  }

  private static boolean pressText(MinecraftClient client, String label) {
    Screen screen = client.currentScreen;
    if (screen == null) {
      fail(client, "No screen open for " + label);
      return false;
    }
    ButtonWidget button = findButton(client, label);
    if (button == null) {
      fail(client, "Button not found on " + screen.getClass().getSimpleName() + ": " + label);
      return false;
    }
    button.onPress();
    return true;
  }

  private static ButtonWidget findButton(MinecraftClient client, String label) {
    Screen screen = client.currentScreen;
    if (screen == null) {
      return null;
    }
    for (Element element : screen.children()) {
      if (element instanceof ButtonWidget button
          && button.active
          && button.getMessage().getString().equals(label)) {
        return button;
      }
    }
    return null;
  }

  private static void beginScreenshot(MinecraftClient client, String filename) {
    File directory = new File(client.runDirectory, "screenshots");
    if (!directory.isDirectory() && !directory.mkdirs()) {
      fail(client, "Could not create screenshot directory " + directory);
      return;
    }
    String file = filename + ".png";
    File target = new File(directory, file);
    if (target.exists() && !target.delete()) {
      LOGGER.warn("Could not remove old screenshot {}", target);
    }
    pendingFile = target;
    pendingName = filename;
    shotTicks = 0;
    ScreenshotRecorder.saveScreenshot(
        client.runDirectory, file, client.getFramebuffer(), message -> {});
  }

  private static boolean screenshotReady(MinecraftClient client) {
    shotTicks++;
    if (shotTicks < 5) {
      return false;
    }
    if (pendingFile != null && pendingFile.isFile() && pendingFile.length() > 0) {
      LOGGER.info("Captured {}", pendingName);
      pendingFile = null;
      pendingName = null;
      return true;
    }
    if (shotTicks > 400) {
      fail(client, "Timed out waiting for screenshot " + pendingName);
    }
    return false;
  }

  private static void fail(MinecraftClient client, String message) {
    LOGGER.error("Capture failed: {}", message);
    state = 16;
    client.scheduleStop();
  }
}
