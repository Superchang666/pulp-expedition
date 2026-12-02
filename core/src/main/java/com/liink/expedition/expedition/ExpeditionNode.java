package com.liink.expedition.expedition;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionNode {
  public final String id;
  public NodeType type;
  public String titleKey;
  public final float x;
  public final float y;
  public final int fuelCost;
  public final List<String> links = new ArrayList<>();
  public boolean visited;
  /** Fight or event already finished. Unresolved combats must be won before leaving. */
  public boolean resolved;
  public int combatTier;
  public String eventId = "";

  public ExpeditionNode(String id, NodeType type, String titleKey, float x, float y, int fuelCost) {
    this.id = id;
    this.type = type;
    this.titleKey = titleKey;
    this.x = x;
    this.y = y;
    this.fuelCost = fuelCost;
  }
}
