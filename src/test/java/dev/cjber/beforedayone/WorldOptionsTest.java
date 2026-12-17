package dev.cjber.beforedayone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class WorldOptionsTest {
  @Test
  void startTimesAreValidTicksAndCycle() {
    Set<String> ids = new HashSet<>();
    Set<Long> ticks = new HashSet<>();
    for (StartTime time : StartTime.values()) {
      assertTrue(ids.add(time.id()), "Duplicate start time id: " + time.id());
      assertTrue(ticks.add(time.ticks()), "Duplicate start time ticks: " + time.ticks());
      assertTrue(time.ticks() >= 0 && time.ticks() < 24000L, "Tick outside day: " + time);
      assertTrue(time.translationKey().startsWith("beforedayone.time."), time.translationKey());
    }
    StartTime time = StartTime.values()[0];
    for (int i = 0; i < StartTime.values().length; i++) {
      time = time.next();
    }
    assertEquals(StartTime.values()[0], time, "next() must cycle through every start time");
  }

  @Test
  void storedStartTimeFallsBackToMorning() {
    for (StartTime time : StartTime.values()) {
      assertEquals(time, StartTime.fromStored(time.id()));
    }
    assertEquals(StartTime.MORNING, StartTime.fromStored(""));
    assertEquals(StartTime.MORNING, StartTime.fromStored("unknown"));
  }

  @Test
  void startWeatherCyclesAndFallsBackToClear() {
    Set<String> ids = new HashSet<>();
    for (StartWeather weather : StartWeather.values()) {
      assertTrue(ids.add(weather.id()), "Duplicate weather id: " + weather.id());
      assertEquals(weather, StartWeather.fromStored(weather.id()));
    }
    assertEquals(StartWeather.CLEAR, StartWeather.fromStored("unknown"));
    StartWeather weather = StartWeather.values()[0];
    for (int i = 0; i < StartWeather.values().length; i++) {
      weather = weather.next();
    }
    assertEquals(StartWeather.values()[0], weather, "next() must cycle through every weather");
  }

  @Test
  void starterKitTablesAreValid() {
    assertTrue(StarterKit.NONE.items().isEmpty(), "The none kit gives nothing");
    Set<String> ids = new HashSet<>();
    for (StarterKit kit : StarterKit.values()) {
      assertTrue(ids.add(kit.id()), "Duplicate kit id: " + kit.id());
      assertEquals(kit, StarterKit.fromStored(kit.id()));
      if (kit == StarterKit.NONE) {
        continue;
      }
      assertFalse(kit.items().isEmpty(), "Kit must have items: " + kit);
      Set<String> itemIds = new HashSet<>();
      for (StarterKit.ItemSpec spec : kit.items()) {
        assertTrue(itemIds.add(spec.itemId()), "Duplicate item in " + kit + ": " + spec.itemId());
        assertTrue(spec.count() > 0 && spec.count() <= 64, "Bad count in " + kit);
        assertTrue(spec.itemId().contains(":"), "Item needs a namespace: " + spec.itemId());
      }
    }
    assertEquals(StarterKit.NONE, StarterKit.fromStored(""));
    assertEquals(StarterKit.NONE, StarterKit.fromStored("unknown"));
  }
}
