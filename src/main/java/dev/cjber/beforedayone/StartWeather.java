package dev.cjber.beforedayone;

public enum StartWeather {
  CLEAR("clear"),
  RAIN("rain"),
  THUNDER("thunder");

  private final String id;

  StartWeather(String id) {
    this.id = id;
  }

  public String id() {
    return id;
  }

  public String translationKey() {
    return "beforedayone.weather." + id;
  }

  public StartWeather next() {
    StartWeather[] values = values();
    return values[(ordinal() + 1) % values.length];
  }

  public static StartWeather fromStored(String value) {
    for (StartWeather weather : values()) {
      if (weather.id.equals(value)) {
        return weather;
      }
    }
    return CLEAR;
  }
}
