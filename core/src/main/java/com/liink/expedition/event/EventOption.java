package com.liink.expedition.event;

public class EventOption {
  public final String id;
  public final String labelKey;
  public final int fuelDelta;
  public final int goldDelta;
  public final boolean startCombat;
  public final String resultKey;
  /** Heal this much HP on every living crew member. */
  public final int healAmount;
  public final int medkitDelta;

  public EventOption(
      String id,
      String labelKey,
      int fuelDelta,
      int goldDelta,
      boolean startCombat,
      String resultKey) {
    this(id, labelKey, fuelDelta, goldDelta, startCombat, resultKey, 0, 0);
  }

  public EventOption(
      String id,
      String labelKey,
      int fuelDelta,
      int goldDelta,
      boolean startCombat,
      String resultKey,
      int healAmount,
      int medkitDelta) {
    this.id = id;
    this.labelKey = labelKey;
    this.fuelDelta = fuelDelta;
    this.goldDelta = goldDelta;
    this.startCombat = startCombat;
    this.resultKey = resultKey;
    this.healAmount = healAmount;
    this.medkitDelta = medkitDelta;
  }
}
