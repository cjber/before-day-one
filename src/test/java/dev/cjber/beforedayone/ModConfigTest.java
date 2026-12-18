package dev.cjber.beforedayone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class ModConfigTest {
  @Test
  void defaultsPrepareNewWorldsWithVanillaChoices() {
    ModConfig config = ModConfig.defaults();
    assertTrue(config.prepareNewWorlds());
    assertEquals(StartTime.MORNING, config.startTime());
    assertEquals(StartWeather.CLEAR, config.weather());
    assertEquals(StarterKit.NONE, config.starterKit());
  }

  @Test
  void parsesEveryField() {
    ModConfig config =
        ModConfig.fromJson(
            """
            {
              "prepareNewWorlds": false,
              "startTime": "sunset",
              "weather": "thunder",
              "starterKit": "builder"
            }
            """);
    assertFalse(config.prepareNewWorlds());
    assertEquals(StartTime.SUNSET, config.startTime());
    assertEquals(StartWeather.THUNDER, config.weather());
    assertEquals(StarterKit.BUILDER, config.starterKit());
  }

  @Test
  void trimsAndIgnoresCaseInChoiceNames() {
    ModConfig config =
        ModConfig.fromJson(
            "{\"startTime\":\" Noon \",\"weather\":\"RAIN\",\"starterKit\":\"FARMER\"}");
    assertEquals(StartTime.NOON, config.startTime());
    assertEquals(StartWeather.RAIN, config.weather());
    assertEquals(StarterKit.FARMER, config.starterKit());
  }

  @Test
  void missingFieldsUseDefaults() {
    ModConfig config = ModConfig.fromJson("{}");
    assertTrue(config.prepareNewWorlds());
    assertEquals(StartTime.MORNING, config.startTime());
    assertEquals(StartWeather.CLEAR, config.weather());
    assertEquals(StarterKit.NONE, config.starterKit());
  }

  @Test
  void invalidValuesFallBackPerField() {
    ModConfig config =
        ModConfig.fromJson(
            "{\"prepareNewWorlds\":\"yes\",\"startTime\":7,\"weather\":\"snow\","
                + "\"starterKit\":\"knight\"}");
    assertTrue(config.prepareNewWorlds());
    assertEquals(StartTime.MORNING, config.startTime());
    assertEquals(StartWeather.CLEAR, config.weather());
    assertEquals(StarterKit.NONE, config.starterKit());

    ModConfig wrongTypes =
        ModConfig.fromJson(
            "{\"prepareNewWorlds\":1,\"startTime\":null,\"weather\":[],\"starterKit\":{}}");
    assertTrue(wrongTypes.prepareNewWorlds());
    assertEquals(StartTime.MORNING, wrongTypes.startTime());
    assertEquals(StartWeather.CLEAR, wrongTypes.weather());
    assertEquals(StarterKit.NONE, wrongTypes.starterKit());
  }

  @Test
  void malformedInputFallsBackToDefaults() {
    for (String input : new String[] {null, "", "  ", "{", "[]", "null", "\"text\""}) {
      assertEquals(ModConfig.defaults(), ModConfig.fromJson(input), "Input: " + input);
    }
  }

  @Test
  void jsonRoundTrips() {
    ModConfig config =
        new ModConfig(false, StartTime.MIDNIGHT, StartWeather.RAIN, StarterKit.TRAVELLER, true);
    String json = config.toJson();
    assertTrue(json.contains("\"prepareNewWorlds\": false"));
    assertTrue(json.contains("\"startTime\": \"midnight\""));
    assertTrue(json.contains("\"weather\": \"rain\""));
    assertTrue(json.contains("\"starterKit\": \"traveller\""));
    assertTrue(json.contains("\"startingCamp\": true"));
    assertEquals(config, ModConfig.fromJson(json));
  }

  @Test
  void nullChoicesFallBackToDefaults() {
    ModConfig config = new ModConfig(true, null, null, null, false);
    assertEquals(StartTime.MORNING, config.startTime());
    assertEquals(StartWeather.CLEAR, config.weather());
    assertEquals(StarterKit.NONE, config.starterKit());
  }

  @Test
  void missingFileIsCreatedWithDefaults(@TempDir Path directory) throws IOException {
    Path path = directory.resolve("nested").resolve(ModConfigFile.FILE_NAME);
    ModConfig config = ModConfigFile.load(path);
    assertEquals(ModConfig.defaults(), config);
    assertTrue(Files.isRegularFile(path));
    String written = Files.readString(path, StandardCharsets.UTF_8);
    assertEquals(ModConfig.defaults(), ModConfig.fromJson(written));
    assertTrue(written.endsWith("\n"));
  }

  @Test
  void savedConfigLoadsBack(@TempDir Path directory) {
    Path path = directory.resolve(ModConfigFile.FILE_NAME);
    ModConfig config =
        new ModConfig(true, StartTime.NOON, StartWeather.THUNDER, StarterKit.BUILDER, false);
    ModConfigFile.save(path, config);
    assertEquals(config, ModConfigFile.load(path));
  }

  @Test
  void malformedFileLoadsDefaults(@TempDir Path directory) throws IOException {
    Path path = directory.resolve(ModConfigFile.FILE_NAME);
    Files.writeString(path, "{not json", StandardCharsets.UTF_8);
    assertEquals(ModConfig.defaults(), ModConfigFile.load(path));
  }

  @Test
  void startingCampIsOffByDefaultAndIgnoresBadValues() {
    assertEquals(false, ModConfig.defaults().startingCamp());
    assertEquals(false, ModConfig.fromJson("{}").startingCamp());
    assertEquals(false, ModConfig.fromJson("{\"startingCamp\":\"yes\"}").startingCamp());
    assertTrue(ModConfig.fromJson("{\"startingCamp\":true}").startingCamp());
  }
}
