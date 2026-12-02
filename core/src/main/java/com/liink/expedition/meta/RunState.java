package com.liink.expedition.meta;

/** State for one expedition attempt. Pouch gold banks only if you extract. */
public class RunState {
  public static final int START_FUEL = 12;

  public int fuel = START_FUEL;
  public int gold = 0;
  public int medkits = 0;
  public long seed;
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
