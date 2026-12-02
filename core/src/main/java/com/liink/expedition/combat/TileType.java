package com.liink.expedition.combat;

public enum TileType {
  FLOOR(true, 0),
  WALL(false, 0),
  HALF_COVER(true, 1),
  FULL_COVER(true, 2);

  public final boolean walkable;
  /** Damage reduction steps applied when defender stands on this tile. */
  public final int coverBonus;

  TileType(boolean walkable, int coverBonus) {
    this.walkable = walkable;
    this.coverBonus = coverBonus;
  }
}
