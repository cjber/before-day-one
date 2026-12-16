package dev.cjber.beforedayone;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.text.Text;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Captures the screenshots in docs/screenshots when BEFORE_DAYONE_CAPTURE is set. Development aid
 * only; it stays inactive otherwise.
 */
final class CaptureMode {
  private static final Logger LOGGER = LoggerFactory.getLogger("BeforeDayOneCapture");
  private static final String WORLD_DIRECTORY = "bd-capture";
  private static final long SEED = 20261216L;
  private static final int STATE_TIMEOUT = 1200;

  private static boolean enabled;
  private static int state;
  private static int ticks;

  private CaptureMode() {}

  static void init() {
    enabled = System.getenv("BEFORE_DAYONE_CAPTURE") != null;
    if (enabled) {
      ClientTickEvents.END_CLIENT_TICK.register(CaptureMode::tick);
    }
  }

  private static void tick(MinecraftClient client) {
    if (!enabled || state == -1) {
      return;
    }
    ticks++;
    if (ticks > STATE_TIMEOUT) {
      fail(client, "Timed out in capture state " + state);
      return;
    }
    if (client.player != null && client.world != null && state >= 1 && state <= 14) {
      client.options.tutorialStep = TutorialStep.NONE;
      client.getTutorialManager().setStep(TutorialStep.NONE);
      client.getToastManager().clear();
    }
    switch (state) {
      case 0 -> {
        if (ticks > 40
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
                    CaptureMode::defaultDimensions);
            go(1);
          } catch (RuntimeException exception) {
            LOGGER.error("Capture world could not be created", exception);
            fail(client, "Could not create the capture world");
          }
        }
      }
      case 1 -> {
        if (client.player != null
            && client.world != null
            && client.currentScreen instanceof PreparationScreen
            && ticks >= 100) {
          if (!press(client, "beforedayone.starting")) {
            return;
          }
          go(2);
        }
      }
      case 2 -> {
        if (client.currentScreen instanceof StartingConditionsScreen && ticks >= 15) {
          screenshot(client, "starting-conditions");
          go(3);
        }
      }
      case 3 -> {
        if (ticks >= 15 && press(client, "gui.done")) {
          go(4);
        }
      }
      case 4 -> {
        if (client.currentScreen instanceof PreparationScreen && ticks >= 10) {
          if (!press(client, "beforedayone.kit")) {
            return;
          }
          go(5);
        }
      }
      case 5 -> {
        if (client.currentScreen instanceof StarterKitScreen && ticks >= 10) {
          if (!press(client, "beforedayone.kit.traveller")) {
            return;
          }
          go(6);
        }
      }
      case 6 -> {
        if (ticks >= 12) {
          screenshot(client, "starter-kit");
          go(7);
        }
      }
      case 7 -> {
        if (ticks >= 15 && press(client, "gui.done")) {
          go(8);
        }
      }
      case 8 -> {
        if (client.currentScreen instanceof PreparationScreen && ticks >= 10) {
          if (!press(client, "beforedayone.presets")) {
            return;
          }
          go(9);
        }
      }
      case 9 -> {
        if (client.currentScreen instanceof RulePresetsScreen && ticks >= 10) {
          if (!press(client, "beforedayone.preset.builder")) {
            return;
          }
          go(10);
        }
      }
      case 10 -> {
        if (ticks >= 12) {
          screenshot(client, "rule-presets");
          go(11);
        }
      }
      case 11 -> {
        if (ticks >= 15 && press(client, "gui.done")) {
          go(12);
        }
      }
      case 12 -> {
        if (client.currentScreen instanceof PreparationScreen && ticks >= 15) {
          screenshot(client, "preparation");
          go(13);
        }
      }
      case 13 -> {
        if (ticks >= 15 && press(client, "beforedayone.start")) {
          go(14);
        }
      }
      case 14 -> {
        if (client.currentScreen == null && client.player != null && ticks >= 140) {
          screenshot(client, "day-one");
          go(15);
        }
      }
      case 15 -> {
        if (ticks >= 20) {
          LOGGER.info("Screenshots captured");
          state = -1;
          client.scheduleStop();
        }
      }
      default -> {}
    }
  }

  private static DimensionOptionsRegistryHolder defaultDimensions(
      DynamicRegistryManager registries) {
    return registries
        .get(RegistryKeys.WORLD_PRESET)
        .getOrThrow(WorldPresets.DEFAULT)
        .createDimensionsRegistryHolder();
  }

  private static void go(int next) {
    state = next;
    ticks = 0;
  }

  private static boolean press(MinecraftClient client, String translationKey) {
    Screen screen = client.currentScreen;
    if (screen == null) {
      fail(client, "No screen open for " + translationKey);
      return false;
    }
    String label = Text.translatable(translationKey).getString();
    for (Element element : screen.children()) {
      if (element instanceof ButtonWidget button
          && button.active
          && button.getMessage().getString().equals(label)) {
        button.onPress();
        return true;
      }
    }
    fail(
        client, "Button not found on " + screen.getClass().getSimpleName() + ": " + translationKey);
    return false;
  }

  private static void screenshot(MinecraftClient client, String name) {
    ScreenshotRecorder.saveScreenshot(
        client.runDirectory, name + ".png", client.getFramebuffer(), message -> {});
  }

  private static void fail(MinecraftClient client, String message) {
    LOGGER.error("Screenshot capture failed: {}", message);
    state = -1;
    client.scheduleStop();
  }
}
