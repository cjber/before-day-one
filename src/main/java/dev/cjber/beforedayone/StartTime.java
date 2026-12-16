package dev.cjber.beforedayone;

public enum StartTime {
  MORNING("morning", 1000L),
  NOON("noon", 6000L),
  SUNSET("sunset", 12000L),
  MIDNIGHT("midnight", 18000L);

  private final String id;
  private final long ticks;

  StartTime(String id, long ticks) {
    this.id = id;
    this.ticks = ticks;
  }

  public String id() {
    return id;
  }

  public long ticks() {
    return ticks;
  }

  public String translationKey() {
    return "beforedayone.time." + id;
  }

  public StartTime next() {
    StartTime[] values = values();
    return values[(ordinal() + 1) % values.length];
  }

  public static StartTime fromStored(String value) {
    for (StartTime time : values()) {
      if (time.id.equals(value)) {
        return time;
      }
    }
    return MORNING;
  }
}
