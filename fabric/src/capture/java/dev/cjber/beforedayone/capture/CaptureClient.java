package dev.cjber.beforedayone.capture;

import dev.cjber.beforedayone.ModBlocks;
import dev.cjber.beforedayone.StartTime;
import dev.cjber.beforedayone.client.BeforeDayOneClient;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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
  // Two sunrise angles over the camp: LEAD_CAMERA is the gallery lead, LEAD_ALT_CAMERA is a
  // second candidate saved outside the gallery for comparison.
  private static final CaptureCamera LEAD_CAMERA =
      new CaptureCamera(new Vec3(679.6, 112.5, -747.5), -134, 8);
  private static final CaptureCamera LEAD_ALT_CAMERA =
      new CaptureCamera(new Vec3(678.2, 112.4, -749.2), -109, 8);
  private static final int LEAD_FOV = 50;
  private static final int RULE_ROW_HEIGHT = 24;
  private static final Viewpoint LEAD_SPOT = new Viewpoint(683.5, 111, -751.5, -40, 0);
  // The camp pieces sit two blocks from the player's block: crate east, bedroll south.
  private static final BlockPos LEAD_CRATE = new BlockPos(685, 111, -752);
  private static final BlockPos LEAD_BEDROLL = new BlockPos(683, 111, -750);

  /** Runs once {@code settle} ticks have passed, then every tick until the action returns true. */
  private record Step(String name, int settle, Predicate<Minecraft> action) {}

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
          if (findButton(client.screen, Component.translatable("beforedayone.start")) == null) {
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
          client.stop();
          return true;
        });
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);
  }

  private void galleryScenes() {
    look(WEST_COAST);
    press("beforedayone.starting");
    chooseStart(StartTime.SUNSET);
    then("sunset sky", 5, client -> client.level.getDayTime() >= StartTime.SUNSET.ticks());
    press(
        Component.translatable(
            "beforedayone.camp.button", Component.translatable("beforedayone.config.off")));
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
    scrollWorldRules();
    shoot("world-rules");
    press("gui.cancel");

    look(CHERRY_RIDGE);
    then(
        "settings screen",
        5,
        client -> {
          client.setScreen(BeforeDayOneClient.configScreen(client.screen));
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
            client.level.getBlockState(LEAD_CRATE).is(ModBlocks.supplyCrate)
                && client.level.getBlockState(LEAD_BEDROLL).is(ModBlocks.bedroll));
    // Starting Survival sets the Midnight clock, so the dawn is set once it has applied.
    command("function beforedayone_capture:lead_light");
    frameLead("lead alt camera", LEAD_ALT_CAMERA);
    shoot("lead-alt");
    frameLead("lead camera", LEAD_CAMERA);
    shoot("lead");
    then(
        "open the crate",
        5,
        client -> {
          client.gameMode.useItemOn(
              client.player,
              InteractionHand.MAIN_HAND,
              new BlockHitResult(Vec3.atCenterOf(LEAD_CRATE), Direction.UP, LEAD_CRATE, false));
          return true;
        });
    then(
        "crate screen",
        20,
        client -> {
          if (!(client.screen instanceof ContainerScreen)) {
            return false;
          }
          parkCursor(client);
          return true;
        });
    shoot("camp-crate");
  }

  private void frameLead(String name, CaptureCamera camera) {
    then(
        name,
        5,
        client -> {
          // First-person with hideGui hides both the player model and the first-person arm.
          client.options.setCameraType(CameraType.FIRST_PERSON);
          client.options.fov().set(LEAD_FOV);
          camera.activate();
          return true;
        });
    awaitTerrain();
  }

  private void scrollWorldRules() {
    then(
        "scroll world rules",
        5,
        client -> {
          if (!(client.screen instanceof EditGameRulesScreen screen)) {
            return false;
          }
          AbstractSelectionList<?> list = findRuleList(screen);
          if (list == null) {
            return false;
          }
          int index = ruleRowIndex(list, GameRules.RULE_KEEPINVENTORY.getDescriptionId());
          if (index < 0) {
            return false;
          }
          // Place Keep inventory after death on the third visible row with whole rows top to
          // bottom (2 GUI px margin at both scissor edges on the 1600x900 capture window).
          list.setScrollAmount((index - 2) * RULE_ROW_HEIGHT + 2);
          parkCursor(client);
          return true;
        });
  }

  private void tick(Minecraft client) {
    Step step = steps.peek();
    if (step == null) {
      return;
    }
    clearOverlays(client);
    ticks++;
    if (ticks > STEP_TIMEOUT) {
      LOGGER.error("Capture failed: timed out at {}", step.name());
      steps.clear();
      client.stop();
    } else if (ticks >= step.settle() && step.action().test(client)) {
      steps.remove();
      ticks = 0;
    }
  }

  private void then(String name, int settle, Predicate<Minecraft> action) {
    steps.add(new Step(name, settle, action));
  }

  /** Presses the active button with this exact label once it is on screen. */
  private void press(Component label) {
    then(
        "button " + label.getString(),
        5,
        client -> {
          Button button = findButton(client.screen, label);
          if (button != null) {
            button.onPress();
          }
          return button != null;
        });
  }

  private void press(String key) {
    press(Component.translatable(key));
  }

  private void press(String key, String valueKey) {
    press(Component.translatable(key, Component.translatable(valueKey)));
  }

  /** Turns the Starting camp button on if it is off. */
  private void campOn() {
    then(
        "camp on",
        5,
        client -> {
          Component off =
              Component.translatable(
                  "beforedayone.camp.button", Component.translatable("beforedayone.config.off"));
          Component on =
              Component.translatable(
                  "beforedayone.camp.button", Component.translatable("beforedayone.config.on"));
          Button button = findButton(client.screen, off);
          if (button != null) {
            button.onPress();
            return false;
          }
          return findButton(client.screen, on) != null;
        });
  }

  /** Cycles the start time button round to this choice. */
  private void chooseStart(StartTime time) {
    then(
        "start at " + time,
        5,
        client -> {
          for (StartTime shown : StartTime.values()) {
            Button button =
                findButton(
                    client.screen,
                    Component.translatable(
                        "beforedayone.time.button",
                        Component.translatable(shown.translationKey())));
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
          IntegratedServer server = client.getSingleplayerServer();
          server.execute(() ->
              server
                  .getCommands()
                  .performPrefixedCommand(
                      server.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                      command));
          return true;
        });
  }

  private void awaitTerrain() {
    then(
        "terrain",
        60,
        client -> terrainLoaded(client) && client.levelRenderer.hasRenderedAllSections());
  }

  private void shoot(String name) {
    then(
        "shot " + name,
        20,
        client -> {
          Screenshot.grab(
              client.gameDirectory, name + ".png", client.getMainRenderTarget(), message -> {});
          return true;
        });
    then(
        "file " + name,
        5,
        client -> new File(client.gameDirectory, "screenshots/" + name + ".png").length() > 0);
  }

  private static boolean terrainLoaded(Minecraft client) {
    ChunkPos centre = client.player.chunkPosition();
    return ChunkPos.rangeClosed(centre, LOADED_RADIUS)
        .filter(pos ->
            (pos.x - centre.x) * (pos.x - centre.x) + (pos.z - centre.z) * (pos.z - centre.z)
                <= LOADED_RADIUS * LOADED_RADIUS)
        .allMatch(pos -> client.level.getChunkSource().hasChunk(pos.x, pos.z));
  }

  /** Opening a screen leaves the cursor in the centre, where it hovers rows and shows tooltips. */
  private static void parkCursor(Minecraft client) {
    long window = client.getWindow().getWindow();
    GLFWCursorPosCallback callback = GLFW.glfwSetCursorPosCallback(window, null);
    GLFW.glfwSetCursorPosCallback(window, callback);
    callback.invoke(window, 1, 1);
  }

  private static boolean createWorld(Minecraft client) {
    if (client.screen == null || client.getOverlay() != null || client.level != null) {
      return false;
    }
    client.getWindow().setWindowed(1600, 900);
    client.options.pauseOnLostFocus = false;
    client.options.showAutosaveIndicator().set(false);
    client.options.renderDistance().set(VIEW_DISTANCE);
    client.options.hideGui = true;
    // Torch smoke reads as black specks in a still image.
    client.options.particles().set(ParticleStatus.MINIMAL);
    client
        .createWorldOpenFlows()
        .createFreshLevel(
            WORLD_DIRECTORY,
            new LevelSettings(
                "Before Day One Capture",
                GameType.SURVIVAL,
                false,
                Difficulty.NORMAL,
                false,
                new GameRules(),
                WorldDataConfiguration.DEFAULT),
            new WorldOptions(SEED, true, false),
            WorldPresets::createNormalWorldDimensions,
            client.screen);
    return true;
  }

  private static void clearOverlays(Minecraft client) {
    client.options.tutorialStep = TutorialSteps.NONE;
    client.getTutorial().setStep(TutorialSteps.NONE);
    client.getToasts().clear();
    client.gui.getChat().clearMessages(true);
  }

  private static AbstractSelectionList<?> findRuleList(Screen screen) {
    for (GuiEventListener child : screen.children()) {
      if (child instanceof AbstractSelectionList<?> list) {
        return list;
      }
    }
    return null;
  }

  private static int ruleRowIndex(AbstractSelectionList<?> list, String descriptionId) {
    String label = Component.translatable(descriptionId).getString();
    List<?> entries = list.children();
    for (int i = 0; i < entries.size(); i++) {
      if (entries.get(i) instanceof ContainerEventHandler row && rowHasRule(row, label)) {
        return i;
      }
    }
    return -1;
  }

  private static boolean rowHasRule(ContainerEventHandler row, String label) {
    for (GuiEventListener child : row.children()) {
      if (child instanceof CycleButton<?> button
          && button.createDefaultNarrationMessage().getString().contains(label)) {
        return true;
      }
    }
    return false;
  }

  private static Button findButton(Screen screen, Component label) {
    if (screen == null) {
      return null;
    }
    return screen.children().stream()
        .filter(Button.class::isInstance)
        .map(Button.class::cast)
        .filter(button -> button.active)
        .filter(button -> button.getMessage().getString().equals(label.getString()))
        .findFirst()
        .orElse(null);
  }
}
