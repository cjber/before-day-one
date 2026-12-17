package dev.cjber.beforedayone.capture;

import dev.cjber.beforedayone.ModMenuIntegration;
import dev.cjber.beforedayone.StartTime;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted client capture mode used by scripts/capture.sh. It runs only when BEFORE_DAYONE_CAPTURE
 * is set and lives in the test-only capture source set, outside the published jar.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("beforedayone-capture");
  private static final String WORLD_DIRECTORY = "bd-capture";
  private static final int STEP_TIMEOUT = 2400;
  private static final int EMPTY_HOTBAR_SLOT = 8;
  private static final int VIEW_DISTANCE = 12;
  private static final int LOADED_RADIUS = VIEW_DISTANCE - 1;

  private static final long SEED = 20261216L;
  private static final Viewpoint CHERRY_SLOPE = new Viewpoint(672.5, 122, -735.5, 195, 5);
  private static final Viewpoint CHERRY_RIDGE = new Viewpoint(672.5, 122, -735.5, 330, 5);
  private static final Viewpoint CHERRY_VALLEY = new Viewpoint(672.5, 122, -735.5, 290, 5);
  private static final Viewpoint FLOWER_LAKE = new Viewpoint(576.5, 84, -527.5, 180, 5);
  private static final Viewpoint WEST_COAST = new Viewpoint(576.5, 83, -495.5, 50, 10);

  /** Runs once {@code settle} ticks have passed, then every tick until the action returns true. */
  private record Step(String name, int settle, Predicate<MinecraftClient> action) {}

  private record Viewpoint(double x, double y, double z, float yaw, float pitch) {}

  private final Deque<Step> steps = new ArrayDeque<>();
  private int ticks;

  @Override
  public void onInitializeClient() {
    if (System.getenv("BEFORE_DAYONE_CAPTURE") == null) {
      return;
    }
    then("title screen", 60, CaptureClient::createWorld);
    then(
        "preparation screen",
        80,
        client -> {
          if (findButton(client.currentScreen, Text.translatable("beforedayone.start")) == null) {
            return false;
          }
          parkCursor(client);
          return true;
        });

    look(WEST_COAST);
    press("beforedayone.starting");
    press("beforedayone.time.button", "beforedayone.time.morning");
    press("beforedayone.time.button", "beforedayone.time.noon");
    then("sunset sky", 5, client -> client.world.getTimeOfDay() == StartTime.SUNSET.ticks());
    shoot("starting-conditions");
    press("beforedayone.time.button", "beforedayone.time.sunset");
    press("beforedayone.time.button", "beforedayone.time.midnight");
    press("beforedayone.time.button", "beforedayone.time.morning");
    press("gui.done");

    look(FLOWER_LAKE);
    press("beforedayone.kit");
    press("beforedayone.kit.traveller");
    shoot("starter-kit");
    press("gui.done");

    look(CHERRY_VALLEY);
    press("beforedayone.presets");
    press("beforedayone.preset.builder");
    shoot("rule-presets");
    press("gui.done");
    press("beforedayone.rules");
    shoot("world-rules");
    press("gui.cancel");

    look(CHERRY_RIDGE);
    then(
        "settings screen",
        5,
        client -> {
          client.setScreen(ModMenuIntegration.configScreen(client.currentScreen));
          return true;
        });
    press("beforedayone.config.time", "beforedayone.time.morning");
    press("beforedayone.config.kit", "beforedayone.kit.none");
    shoot("settings");
    press("gui.done");

    look(CHERRY_SLOPE);
    shoot("preparation");

    press("beforedayone.start");
    then(
        "day one",
        5,
        client -> {
          client.player.getInventory().selectedSlot = EMPTY_HOTBAR_SLOT;
          client.options.hudHidden = false;
          client.gameRenderer.setRenderHand(false);
          return client.currentScreen == null;
        });
    then("inventory sync", 60, client -> true);
    shoot("day-one");
    then(
        "finish",
        20,
        client -> {
          LOGGER.info("Before Day One screenshots captured");
          client.scheduleStop();
          return true;
        });
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);
  }

  private void tick(MinecraftClient client) {
    Step step = steps.peek();
    if (step == null) {
      return;
    }
    clearOverlays(client);
    ticks++;
    if (ticks > STEP_TIMEOUT) {
      LOGGER.error("Capture failed: timed out at {}", step.name());
      steps.clear();
      client.scheduleStop();
    } else if (ticks >= step.settle() && step.action().test(client)) {
      steps.remove();
      ticks = 0;
    }
  }

  private void then(String name, int settle, Predicate<MinecraftClient> action) {
    steps.add(new Step(name, settle, action));
  }

  /** Presses the active button with this exact label once it is on screen. */
  private void press(Text label) {
    then(
        "button " + label.getString(),
        5,
        client -> {
          ButtonWidget button = findButton(client.currentScreen, label);
          if (button != null) {
            button.onPress();
          }
          return button != null;
        });
  }

  private void press(String key) {
    press(Text.translatable(key));
  }

  private void press(String key, String valueKey) {
    press(Text.translatable(key, Text.translatable(valueKey)));
  }

  /** Moves the player and waits until the terrain in view has been drawn. */
  private void look(Viewpoint view) {
    then(
        "viewpoint",
        5,
        client -> {
          IntegratedServer server = client.getServer();
          String command =
              String.format(
                  Locale.ROOT,
                  "tp @a %.2f %.2f %.2f %.2f %.2f",
                  view.x(),
                  view.y(),
                  view.z(),
                  view.yaw(),
                  view.pitch());
          server.execute(() ->
              server
                  .getCommandManager()
                  .executeWithPrefix(server.getCommandSource().withSilent(), command));
          return true;
        });
    then(
        "terrain",
        60,
        client -> terrainLoaded(client) && client.worldRenderer.isTerrainRenderComplete());
  }

  private void shoot(String name) {
    then(
        "shot " + name,
        20,
        client -> {
          ScreenshotRecorder.saveScreenshot(
              client.runDirectory, name + ".png", client.getFramebuffer(), message -> {});
          return true;
        });
    then(
        "file " + name,
        5,
        client -> new File(client.runDirectory, "screenshots/" + name + ".png").length() > 0);
  }

  private static boolean terrainLoaded(MinecraftClient client) {
    ChunkPos centre = client.player.getChunkPos();
    return ChunkPos.stream(centre, LOADED_RADIUS)
        .filter(pos ->
            MathHelper.square(pos.x - centre.x) + MathHelper.square(pos.z - centre.z)
                <= MathHelper.square(LOADED_RADIUS))
        .allMatch(pos -> client.world.getChunkManager().isChunkLoaded(pos.x, pos.z));
  }

  /** Opening a screen leaves the cursor in the centre, where it hovers rows and shows tooltips. */
  private static void parkCursor(MinecraftClient client) {
    long window = client.getWindow().getHandle();
    GLFWCursorPosCallback callback = GLFW.glfwSetCursorPosCallback(window, null);
    GLFW.glfwSetCursorPosCallback(window, callback);
    callback.invoke(window, 1, 1);
  }

  private static boolean createWorld(MinecraftClient client) {
    if (client.currentScreen == null || client.getOverlay() != null) {
      return false;
    }
    client.getWindow().setWindowedSize(1600, 900);
    client.options.pauseOnLostFocus = false;
    client.options.getViewDistance().setValue(VIEW_DISTANCE);
    client.options.hudHidden = true;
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
            registries ->
                registries
                    .get(RegistryKeys.WORLD_PRESET)
                    .getOrThrow(WorldPresets.DEFAULT)
                    .createDimensionsRegistryHolder());
    return true;
  }

  private static void clearOverlays(MinecraftClient client) {
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    client.getToastManager().clear();
    client.inGameHud.getChatHud().clear(true);
  }

  private static ButtonWidget findButton(Screen screen, Text label) {
    if (screen == null) {
      return null;
    }
    return screen.children().stream()
        .filter(ButtonWidget.class::isInstance)
        .map(ButtonWidget.class::cast)
        .filter(button -> button.active)
        .filter(button -> button.getMessage().getString().equals(label.getString()))
        .findFirst()
        .orElse(null);
  }
}
