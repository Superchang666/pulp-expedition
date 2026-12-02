package com.liink.expedition.combat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** 4-directional BFS pathfinding for small tactics maps. */
public final class GridPathfinder {
  private GridPathfinder() {}

  public static final class Point {
    public final int x;
    public final int y;

    public Point(int x, int y) {
      this.x = x;
      this.y = y;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (!(o instanceof Point)) return false;
      Point point = (Point) o;
      return x == point.x && y == point.y;
    }

    @Override
    public int hashCode() {
      return Objects.hash(x, y);
    }
  }

  public static Set<Point> reachable(GridMap map, CombatBoard board, Unit mover, int maxSteps) {
    Set<Point> result = new HashSet<>();
    ArrayDeque<Point> queue = new ArrayDeque<>();
    Map<Point, Integer> dist = new HashMap<>();
    Point start = new Point(mover.x, mover.y);
    queue.add(start);
    dist.put(start, 0);
    while (!queue.isEmpty()) {
      Point cur = queue.removeFirst();
      int d = dist.get(cur);
      if (d > 0) {
        result.add(cur);
      }
      if (d == maxSteps) {
        continue;
      }
      for (Point n : neighbors(cur)) {
        if (!map.isWalkable(n.x, n.y)) {
          continue;
        }
        Unit occupant = board.unitAt(n.x, n.y);
        if (occupant != null && occupant != mover) {
          continue;
        }
        if (dist.containsKey(n)) {
          continue;
        }
        dist.put(n, d + 1);
        queue.addLast(n);
      }
    }
    return result;
  }

  public static List<Point> findPath(GridMap map, CombatBoard board, Unit mover, int goalX, int goalY, int maxSteps) {
    Point goal = new Point(goalX, goalY);
    if (!reachable(map, board, mover, maxSteps).contains(goal) && !(goalX == mover.x && goalY == mover.y)) {
      return Collections.emptyList();
    }
    ArrayDeque<Point> queue = new ArrayDeque<>();
    Map<Point, Point> cameFrom = new HashMap<>();
    Map<Point, Integer> dist = new HashMap<>();
    Point start = new Point(mover.x, mover.y);
    queue.add(start);
    dist.put(start, 0);
    cameFrom.put(start, null);
    while (!queue.isEmpty()) {
      Point cur = queue.removeFirst();
      if (cur.equals(goal)) {
        return reconstruct(cameFrom, cur);
      }
      int d = dist.get(cur);
      if (d == maxSteps) {
        continue;
      }
      for (Point n : neighbors(cur)) {
        if (!map.isWalkable(n.x, n.y)) {
          continue;
        }
        Unit occupant = board.unitAt(n.x, n.y);
        if (occupant != null && occupant != mover) {
          continue;
        }
        if (dist.containsKey(n)) {
          continue;
        }
        dist.put(n, d + 1);
        cameFrom.put(n, cur);
        queue.addLast(n);
      }
    }
    return Collections.emptyList();
  }

  private static List<Point> reconstruct(Map<Point, Point> cameFrom, Point end) {
    List<Point> path = new ArrayList<>();
    Point cur = end;
    while (cur != null) {
      path.add(cur);
      cur = cameFrom.get(cur);
    }
    Collections.reverse(path);
    if (!path.isEmpty()) {
      path.remove(0); // drop start
    }
    return path;
  }

  private static List<Point> neighbors(Point p) {
    List<Point> list = new ArrayList<>(4);
    list.add(new Point(p.x + 1, p.y));
    list.add(new Point(p.x - 1, p.y));
    list.add(new Point(p.x, p.y + 1));
    list.add(new Point(p.x, p.y - 1));
    return list;
  }

  public static int manhattan(int x1, int y1, int x2, int y2) {
    return Math.abs(x1 - x2) + Math.abs(y1 - y2);
  }
}
