package com.liink.expedition.event;

public class EventOption {
  public final String id;
  public final String labelKey;
  public final int fuelDelta;
  public final int goldDelta;
  public final boolean startCombat;
  public final String resultKey;

  public EventOption(
      String id,
      String labelKey,
      int fuelDelta,
      int goldDelta,
      boolean startCombat,
      String resultKey) {
    this.id = id;
    this.labelKey = labelKey;
    this.fuelDelta = fuelDelta;
    this.goldDelta = goldDelta;
    this.startCombat = startCombat;
    this.resultKey = resultKey;
  }
}
