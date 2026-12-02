package com.liink.expedition.combat;

import com.liink.expedition.expedition.ExpeditionRun;
import com.liink.expedition.i18n.Text;
import com.liink.expedition.meta.CrewMember;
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
    board.units.add(new Unit("reed", "Reed", Team.PLAYER, 1, 1, 10, 2, 1, 1, 5, 3));
    board.units.add(new Unit("mara", "Mara", Team.PLAYER, 1, 3, 8, 2, 1, 1, 3, 4));
    board.units.add(new Unit("raider_a", "Raider A", Team.ENEMY, 10, 6, 8, 2, 1, 1, 3, 3));
    board.units.add(new Unit("raider_b", "Raider B", Team.ENEMY, 10, 4, 8, 2, 1, 1, 4, 2));
    return board;
  }

  /** Build a fight from the living crew. Wounds carry in; survivors carry out. */
  public static CombatBoard encounter(ExpeditionRun run, Text text) {
    int tier = Math.max(0, Math.min(2, run.nextCombatTier));
    GridMap map = tier >= 2 ? GridMap.bunkerArena() : GridMap.demoArena();
    CombatBoard board = new CombatBoard(map);
    int y = 1;
    for (CrewMember member : run.livingParty()) {
      Unit unit =
          new Unit(
              member.id,
              text.get(member.nameKey),
              Team.PLAYER,
              1,
              y,
              member.maxHp,
              2,
              1,
              1,
              member.attackRange,
              member.attackDamage);
      unit.hp = member.hp;
      board.units.add(unit);
      y += 2;
    }
    addEnemies(board, tier, text);
    return board;
  }

  private static void addEnemies(CombatBoard board, int tier, Text text) {
    if (tier <= 0) {
      board.units.add(enemy("e1", text, "enemy.raider", "1", 10, 6, 7, 3, 3));
      board.units.add(enemy("e2", text, "enemy.raider", "2", 10, 4, 7, 4, 2));
      return;
    }
    if (tier == 1) {
      board.units.add(enemy("e1", text, "enemy.raider", "1", 10, 6, 9, 4, 3));
      board.units.add(enemy("e2", text, "enemy.gunner", "2", 10, 3, 8, 5, 3));
      return;
    }
    board.units.add(enemy("e1", text, "enemy.gunner", "1", 10, 6, 8, 5, 3));
    board.units.add(enemy("e2", text, "enemy.brute", "2", 10, 4, 14, 2, 4));
    board.units.add(enemy("e3", text, "enemy.raider", "3", 9, 2, 8, 3, 3));
  }

  private static Unit enemy(
      String id, Text text, String nameKey, String index, int x, int y, int hp, int range, int damage) {
    return new Unit(id, text.format("enemy.named", text.get(nameKey), index), Team.ENEMY, x, y, hp, 2, 1, 1, range, damage);
  }
}
