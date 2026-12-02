package com.liink.expedition.combat;

import java.util.ArrayList;
import java.util.List;

public class CombatBoard {
  public final GridMap map;
  public final List<Unit> units = new ArrayList<>();

  public CombatBoard(GridMap map) {
    this.map = map;
  }

  public Unit unitAt(int x, int y) {
    for (Unit u : units) {
      if (u.alive && u.x == x && u.y == y) {
        return u;
      }
    }
    return null;
  }

  public List<Unit> living(Team team) {
    List<Unit> list = new ArrayList<>();
    for (Unit u : units) {
      if (u.alive && u.team == team) {
        list.add(u);
      }
    }
    return list;
  }

  public boolean teamWiped(Team team) {
    return living(team).isEmpty();
  }

  public static CombatBoard demoSkirmish() {
    CombatBoard board = new CombatBoard(GridMap.demoArena());
    board.units.add(new Unit("Jackson", Team.PLAYER, 1, 1, 10, 2, 1, 1, 4, 3));
    board.units.add(new Unit("Shani", Team.PLAYER, 1, 3, 8, 2, 1, 1, 3, 4));
    board.units.add(new Unit("Raider A", Team.ENEMY, 10, 6, 8, 2, 1, 1, 3, 3));
    board.units.add(new Unit("Raider B", Team.ENEMY, 10, 4, 8, 2, 1, 1, 4, 2));
    return board;
  }
}
