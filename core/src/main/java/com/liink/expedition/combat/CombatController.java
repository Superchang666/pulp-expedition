package com.liink.expedition.combat;

import com.liink.expedition.combat.GridPathfinder.Point;
import com.liink.expedition.i18n.Text;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Pure combat rules + turn flow. Rendering stays in {@link com.liink.expedition.ui.CombatScreen}.
 */
public class CombatController {
  public enum Phase {
    PLAYER_SELECT,
    PLAYER_COMMAND,
    ENEMY_TURN,
    VICTORY,
    DEFEAT
  }

  public final CombatBoard board;
  public Phase phase = Phase.PLAYER_SELECT;
  public Unit selected;
  public String status;
  public int round = 1;

  private final Text text;
  private final List<String> log = new ArrayList<>();

  public CombatController(CombatBoard board, Text text) {
    this.board = board;
    this.text = text;
    this.status = text.get("status.select_unit");
    refreshPlayerAp();
    append(text.format("log.round_player", 1));
    if (board.teamWiped(Team.PLAYER)) {
      phase = Phase.DEFEAT;
      status = text.get("status.defeat");
    }
  }

  /** Refresh status/log strings after a language change mid-combat. */
  public void refreshLocale() {
    if (phase == Phase.VICTORY) {
      status = text.get("status.victory");
    } else if (phase == Phase.DEFEAT) {
      status = text.get("status.defeat");
    } else if (phase == Phase.ENEMY_TURN) {
      status = text.get("status.enemy_turn");
    } else if (selected != null) {
      status = text.format("status.selected", selected.name);
    } else {
      status = text.format("status.round_select", round);
    }
  }

  public List<String> recentLog(int max) {
    int from = Math.max(0, log.size() - max);
    return new ArrayList<>(log.subList(from, log.size()));
  }

  public Set<Point> moveTargets() {
    if (selected == null || !selected.canAct()) {
      return Set.of();
    }
    int steps = selected.actionPoints / selected.moveCost;
    return GridPathfinder.reachable(board.map, board, selected, steps);
  }

  public List<Unit> shootTargets() {
    List<Unit> targets = new ArrayList<>();
    if (selected == null || selected.actionPoints < selected.attackCost) {
      return targets;
    }
    for (Unit enemy : board.living(Team.ENEMY)) {
      if (GridPathfinder.manhattan(selected.x, selected.y, enemy.x, enemy.y) <= selected.attackRange) {
        targets.add(enemy);
      }
    }
    return targets;
  }

  public void selectUnit(Unit unit) {
    if (phase != Phase.PLAYER_SELECT && phase != Phase.PLAYER_COMMAND) {
      return;
    }
    if (unit == null || unit.team != Team.PLAYER || !unit.alive) {
      return;
    }
    selected = unit;
    phase = Phase.PLAYER_COMMAND;
    status = text.format("status.selected", unit.name);
  }

  public boolean tryMove(int x, int y) {
    if (phase != Phase.PLAYER_COMMAND || selected == null || !selected.canAct()) {
      return false;
    }
    int steps = selected.actionPoints / selected.moveCost;
    List<Point> path = GridPathfinder.findPath(board.map, board, selected, x, y, steps);
    if (path.isEmpty()) {
      status = text.get("status.cannot_move");
      return false;
    }
    selected.x = x;
    selected.y = y;
    selected.actionPoints -= path.size() * selected.moveCost;
    append(text.format("log.moved", selected.name, x, y, selected.actionPoints));
    status = text.format("status.unit_ap", selected.name, selected.actionPoints);
    afterPlayerAction();
    return true;
  }

  public boolean tryShoot(Unit target) {
    if (phase != Phase.PLAYER_COMMAND || selected == null || target == null) {
      return false;
    }
    if (target.team != Team.ENEMY || !target.alive) {
      return false;
    }
    if (selected.actionPoints < selected.attackCost) {
      status = text.get("status.not_enough_ap");
      return false;
    }
    if (GridPathfinder.manhattan(selected.x, selected.y, target.x, target.y) > selected.attackRange) {
      status = text.get("status.out_of_range");
      return false;
    }
    int damage = resolveDamage(selected, target);
    selected.actionPoints -= selected.attackCost;
    target.takeDamage(damage);
    append(text.format("log.shoots", selected.name, target.name, damage, target.hp));
    status = text.format("status.took_damage", target.name, damage);
    afterPlayerAction();
    return true;
  }

  public void endSelectedTurn() {
    if (selected != null) {
      selected.actionPoints = 0;
      append(text.format("log.ends_actions", selected.name));
    }
    selected = null;
    phase = Phase.PLAYER_SELECT;
    status = text.get("status.select_or_end");
    if (!anyPlayerCanAct()) {
      startEnemyTurn();
    }
  }

  public void endPlayerTurn() {
    if (phase != Phase.PLAYER_SELECT && phase != Phase.PLAYER_COMMAND) {
      return;
    }
    selected = null;
    startEnemyTurn();
  }

  private void afterPlayerAction() {
    if (board.teamWiped(Team.ENEMY)) {
      phase = Phase.VICTORY;
      status = text.get("status.victory");
      append(text.get("log.all_enemies_defeated"));
      return;
    }
    if (selected != null && !selected.canAct()) {
      selected = null;
      phase = Phase.PLAYER_SELECT;
      status = text.get("status.select_or_end");
    }
    if (!anyPlayerCanAct()) {
      startEnemyTurn();
    }
  }

  private boolean anyPlayerCanAct() {
    for (Unit u : board.living(Team.PLAYER)) {
      if (u.canAct()) {
        return true;
      }
    }
    return false;
  }

  private void startEnemyTurn() {
    phase = Phase.ENEMY_TURN;
    status = text.get("status.enemy_turn");
    append(text.get("log.enemy_turn"));
    for (Unit enemy : board.living(Team.ENEMY)) {
      enemy.refreshTurn();
      runEnemyAi(enemy);
      if (board.teamWiped(Team.PLAYER)) {
        phase = Phase.DEFEAT;
        status = text.get("status.defeat");
        append(text.get("log.party_wiped"));
        return;
      }
    }
    if (board.teamWiped(Team.ENEMY)) {
      phase = Phase.VICTORY;
      status = text.get("status.victory");
      return;
    }
    round++;
    refreshPlayerAp();
    phase = Phase.PLAYER_SELECT;
    status = text.format("status.round_select", round);
    append(text.format("log.round_player", round));
  }

  private void refreshPlayerAp() {
    for (Unit u : board.living(Team.PLAYER)) {
      u.refreshTurn();
    }
  }

  private void runEnemyAi(Unit enemy) {
    Unit target = nearest(enemy, Team.PLAYER);
    if (target == null) {
      return;
    }
    if (GridPathfinder.manhattan(enemy.x, enemy.y, target.x, target.y) > enemy.attackRange) {
      int steps = enemy.actionPoints / enemy.moveCost;
      Set<Point> reach = GridPathfinder.reachable(board.map, board, enemy, steps);
      Point best = null;
      int bestScore = Integer.MAX_VALUE;
      for (Point p : reach) {
        int score = GridPathfinder.manhattan(p.x, p.y, target.x, target.y);
        if (score < bestScore) {
          bestScore = score;
          best = p;
        }
      }
      if (best != null) {
        List<Point> path = GridPathfinder.findPath(board.map, board, enemy, best.x, best.y, steps);
        if (!path.isEmpty()) {
          enemy.x = best.x;
          enemy.y = best.y;
          enemy.actionPoints -= path.size() * enemy.moveCost;
          append(text.format("log.advances", enemy.name, best.x, best.y));
        }
      }
    }
    if (enemy.actionPoints >= enemy.attackCost
        && GridPathfinder.manhattan(enemy.x, enemy.y, target.x, target.y) <= enemy.attackRange) {
      int damage = resolveDamage(enemy, target);
      enemy.actionPoints -= enemy.attackCost;
      target.takeDamage(damage);
      append(text.format("log.enemy_shoots", enemy.name, target.name, damage));
    }
  }

  private Unit nearest(Unit from, Team team) {
    return board.living(team).stream()
        .min(Comparator.comparingInt(u -> GridPathfinder.manhattan(from.x, from.y, u.x, u.y)))
        .orElse(null);
  }

  public int resolveDamage(Unit attacker, Unit defender) {
    int cover = board.map.get(defender.x, defender.y).coverBonus;
    return Math.max(1, attacker.attackDamage - cover);
  }

  private void append(String line) {
    log.add(line);
  }
}
