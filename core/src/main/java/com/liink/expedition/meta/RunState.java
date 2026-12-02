package com.liink.expedition.meta;

/** Persistent state for one expedition attempt (Pathway-like run). */
public class RunState {
  public int fuel = 12;
  public int gold = 0;
  public int partySize = 2;
  public boolean runActive = true;
  public boolean runWon = false;
  public boolean runLost = false;
  public String lastResult = "";

  public static RunState fresh() {
    return new RunState();
  }

  public void addLoot(int amount) {
    gold += Math.max(0, amount);
  }

  public boolean spendFuel(int cost) {
    if (fuel < cost) {
      return false;
    }
    fuel -= cost;
    return true;
  }
}
