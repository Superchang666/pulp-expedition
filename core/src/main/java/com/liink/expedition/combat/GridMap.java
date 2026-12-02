package com.liink.expedition.combat;

/** Orthogonal combat grid. Tiled integration can replace {@link #demoArena()} later. */
public class GridMap {
  public final int width;
  public final int height;
  private final TileType[] tiles;

  public GridMap(int width, int height) {
    this.width = width;
    this.height = height;
    this.tiles = new TileType[width * height];
    for (int i = 0; i < tiles.length; i++) {
      tiles[i] = TileType.FLOOR;
    }
  }

  public TileType get(int x, int y) {
    if (!inBounds(x, y)) {
      return TileType.WALL;
    }
    return tiles[index(x, y)];
  }

  public void set(int x, int y, TileType type) {
    if (inBounds(x, y)) {
      tiles[index(x, y)] = type;
    }
  }

  public boolean inBounds(int x, int y) {
    return x >= 0 && y >= 0 && x < width && y < height;
  }

  public boolean isWalkable(int x, int y) {
    return get(x, y).walkable;
  }

  private int index(int x, int y) {
    return y * width + x;
  }

  /** Hand-authored 12x8 arena with cover and a central wall cluster. */
  public static GridMap demoArena() {
    GridMap map = new GridMap(12, 8);
    // Borders stay floor so units can hug edges; interior walls/cover.
    int[][] walls = {
      {3, 2}, {3, 3}, {3, 4},
      {8, 3}, {8, 4}, {8, 5}
    };
    for (int[] w : walls) {
      map.set(w[0], w[1], TileType.WALL);
    }
    int[][] half = {
      {2, 5}, {4, 1}, {5, 6}, {7, 2}, {9, 6}, {6, 4}
    };
    for (int[] c : half) {
      map.set(c[0], c[1], TileType.HALF_COVER);
    }
    map.set(5, 3, TileType.FULL_COVER);
    map.set(6, 5, TileType.FULL_COVER);
    return map;
  }

  /** A second layout so later fights are not the same sandbox. */
  public static GridMap bunkerArena() {
    GridMap map = new GridMap(12, 8);
    int[][] walls = {
      {6, 1}, {6, 2}, {6, 3},
      {6, 5}, {6, 6}
    };
    for (int[] w : walls) {
      map.set(w[0], w[1], TileType.WALL);
    }
    int[][] full = {
      {4, 2}, {4, 6}, {8, 3}, {9, 5}
    };
    for (int[] c : full) {
      map.set(c[0], c[1], TileType.FULL_COVER);
    }
    map.set(3, 4, TileType.HALF_COVER);
    map.set(7, 4, TileType.HALF_COVER);
    map.set(10, 1, TileType.HALF_COVER);
    return map;
  }
}
