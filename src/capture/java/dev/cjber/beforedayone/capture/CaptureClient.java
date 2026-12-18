package dev.cjber.beforedayone.capture;

import dev.cjber.beforedayone.ModBlocks;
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
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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
  private static final int VIEW_DISTANCE = 16;
  private static final int LOADED_RADIUS = VIEW_DISTANCE - 1;

  private static final long SEED = 20261216L;
  private static final Viewpoint CHERRY_SLOPE = new Viewpoint(672.5, 122, -735.5, 195, 5);
  private static final Viewpoint CHERRY_RIDGE = new Viewpoint(672.5, 122, -735.5, 330, 5);
  private static final Viewpoint CHERRY_VALLEY = new Viewpoint(672.5, 122, -735.5, 290, 5);
  private static final Viewpoint FLOWER_LAKE = new Viewpoint(576.5, 84, -527.5, 180, 5);
  private static final Viewpoint WEST_COAST = new Viewpoint(576.5, 83, -495.5, 50, 10);
  private static final CaptureCamera LEAD_CAMERA =
      new CaptureCamera(new Vec3d(677, 113.6, -745), -130, 12);
  private static final int LEAD_FOV = 50;
  private static final Viewpoint LEAD_SPOT = new Viewpoint(683.5, 111, -751.5, -40, 0);
  // The camp pieces sit two blocks from the player's block: crate east, bedroll south.
  private static final BlockPos LEAD_CRATE = new BlockPos(685, 111, -752);
  private static final BlockPos LEAD_BEDROLL = new BlockPos(683, 111, -750);

  /** Runs once {@code settle} ticks have passed, then every tick until the action returns true. */
  private record Step(String name, int settle, Predicate<MinecraftClient> action) {}

  private record Viewpoint(double x, double y, double z, float yaw, float pitch) {}

  private final Deque<Step> steps = new ArrayDeque<>();
  private int ticks;

  @Override
  public void onInitializeClient() {
    String scenes = System.getenv("BEFORE_DAYONE_CAPTURE");
    if (scenes == null) {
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

    if (!scenes.equals("lead")) {
      galleryScenes();
    }
    leadScene();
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

  private void galleryScenes() {
    look(WEST_COAST);
    press("beforedayone.starting");
    chooseStart(StartTime.SUNSET);
    then("sunset sky", 5, client -> client.world.getTimeOfDay() >= StartTime.SUNSET.ticks());
    press(
        Text.translatable(
            "beforedayone.camp.button", Text.translatable("beforedayone.config.off")));
    shoot("starting-conditions");
    chooseStart(StartTime.NOON);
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
  }

  /** The first sunrise after a Midnight start, at the camp the mod builds beside the player. */
  private void leadScene() {
    look(CHERRY_SLOPE);
    press("beforedayone.starting");
    chooseStart(StartTime.MIDNIGHT);
    campOn();
    press("gui.done");
    press("beforedayone.kit");
    press("beforedayone.kit.builder");
    press("gui.done");
    // The camp goes up around the player when Survival starts, so the shelf comes first.
    command("function beforedayone_capture:lead_shelf");
    look(LEAD_SPOT);
    press("beforedayone.start");
    then(
        "camp built",
        10,
        client ->
            client.world.getBlockState(LEAD_CRATE).isOf(ModBlocks.SUPPLY_CRATE)
                && client.world.getBlockState(LEAD_BEDROLL).isOf(ModBlocks.BEDROLL));
    // Starting Survival sets the Midnight clock, so the dawn is set once it has applied.
    command("function beforedayone_capture:lead_light");
    then(
        "lead camera",
        5,
        client -> {
          // A teleport turns only the head; the body keeps its old yaw.
          ClientPlayerEntity player = client.player;
          player.setBodyYaw(player.getYaw());
          player.prevBodyYaw = player.getYaw();
          client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
          client.options.getFov().setValue(LEAD_FOV);
          LEAD_CAMERA.activate();
          return true;
        });
    awaitTerrain();
    shoot("lead");
    then(
        "open the crate",
        5,
        client -> {
          client.interactionManager.interactBlock(
              client.player,
              Hand.MAIN_HAND,
              new BlockHitResult(Vec3d.ofCenter(LEAD_CRATE), Direction.UP, LEAD_CRATE, false));
          return true;
        });
    then(
        "crate screen",
        20,
        client -> {
          if (!(client.currentScreen instanceof GenericContainerScreen)) {
            return false;
          }
          parkCursor(client);
          return true;
        });
    shoot("camp-crate");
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

  /** Turns the Starting camp button on if it is off. */
  private void campOn() {
    then(
        "camp on",
        5,
        client -> {
          Text off =
              Text.translatable(
                  "beforedayone.camp.button", Text.translatable("beforedayone.config.off"));
          Text on =
              Text.translatable(
                  "beforedayone.camp.button", Text.translatable("beforedayone.config.on"));
          ButtonWidget button = findButton(client.currentScreen, off);
          if (button != null) {
            button.onPress();
            return false;
          }
          return findButton(client.currentScreen, on) != null;
        });
  }

  /** Cycles the start time button round to this choice. */
  private void chooseStart(StartTime time) {
    then(
        "start at " + time,
        5,
        client -> {
          for (StartTime shown : StartTime.values()) {
            ButtonWidget button =
                findButton(
                    client.currentScreen,
                    Text.translatable(
                        "beforedayone.time.button", Text.translatable(shown.translationKey())));
            if (button != null) {
              if (shown == time) {
                return true;
              }
              button.onPress();
              return false;
            }
          }
          return false;
        });
  }

  /** Moves the player and waits until the terrain in view has been drawn. */
  private void look(Viewpoint view) {
    command(
        String.format(
            Locale.ROOT,
            "tp @a %.2f %.2f %.2f %.2f %.2f",
            view.x(),
            view.y(),
            view.z(),
            view.yaw(),
            view.pitch()));
    awaitTerrain();
  }

  private void command(String command) {
    then(
        command,
        5,
        client -> {
          IntegratedServer server = client.getServer();
          server.execute(() ->
              server
                  .getCommandManager()
                  .executeWithPrefix(server.getCommandSource().withSilent(), command));
          return true;
        });
  }

  private void awaitTerrain() {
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
    // Torch smoke reads as black specks in a still image.
    client.options.getParticles().setValue(ParticlesMode.MINIMAL);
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
