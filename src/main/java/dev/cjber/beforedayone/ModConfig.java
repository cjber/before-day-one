package dev.cjber.beforedayone;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.Locale;

public record ModConfig(
    boolean prepareNewWorlds,
    StartTime startTime,
    StartWeather weather,
    StarterKit starterKit,
    boolean startingCamp) {
  private static final Gson GSON =
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

  public ModConfig {
    startTime = startTime == null ? StartTime.MORNING : startTime;
    weather = weather == null ? StartWeather.CLEAR : weather;
    starterKit = starterKit == null ? StarterKit.NONE : starterKit;
  }

  public static ModConfig defaults() {
    return new ModConfig(true, StartTime.MORNING, StartWeather.CLEAR, StarterKit.NONE, false);
  }

  public static ModConfig fromJson(String json) {
    if (json == null || json.isBlank()) {
      return defaults();
    }
    JsonElement root;
    try {
      root = JsonParser.parseString(json);
    } catch (RuntimeException exception) {
      return defaults();
    }
    if (root == null || !root.isJsonObject()) {
      return defaults();
    }
    JsonObject object = root.getAsJsonObject();
    boolean prepare = booleanValue(object.get("prepareNewWorlds"), true);
    StartTime time = StartTime.fromStored(stringValue(object.get("startTime")));
    StartWeather weather = StartWeather.fromStored(stringValue(object.get("weather")));
    StarterKit kit = StarterKit.fromStored(stringValue(object.get("starterKit")));
    boolean camp = booleanValue(object.get("startingCamp"), false);
    return new ModConfig(prepare, time, weather, kit, camp);
  }

  public String toJson() {
    JsonObject object = new JsonObject();
    object.addProperty("prepareNewWorlds", prepareNewWorlds);
    object.addProperty("startTime", startTime.id());
    object.addProperty("weather", weather.id());
    object.addProperty("starterKit", starterKit.id());
    object.addProperty("startingCamp", startingCamp);
    return GSON.toJson(object);
  }

  private static boolean booleanValue(JsonElement element, boolean fallback) {
    if (element == null || !element.isJsonPrimitive()) {
      return fallback;
    }
    JsonPrimitive primitive = element.getAsJsonPrimitive();
    return primitive.isBoolean() ? primitive.getAsBoolean() : fallback;
  }

  private static String stringValue(JsonElement element) {
    if (element == null || !element.isJsonPrimitive()) {
      return "";
    }
    JsonPrimitive primitive = element.getAsJsonPrimitive();
    if (!primitive.isString()) {
      return "";
    }
    return primitive.getAsString().trim().toLowerCase(Locale.ROOT);
  }
}
