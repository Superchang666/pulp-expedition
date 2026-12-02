package com.liink.expedition.combat;

/** Lightweight smoke checks without OpenGL (run via {@code main}). */
public final class CombatControllerTest {
  private CombatControllerTest() {}

  public static void main(String[] args) {
    CombatController combat = new CombatController(CombatBoard.demoSkirmish());
    Unit jackson = combat.board.living(Team.PLAYER).get(0);
    combat.selectUnit(jackson);
    assert combat.selected == jackson : "select failed";
    assert !combat.moveTargets().isEmpty() : "expected move range";
    boolean moved = combat.tryMove(2, 1);
    assert moved : "move failed";
    Unit enemy = combat.board.living(Team.ENEMY).get(0);
    // Force adjacent-ish shoot by teleporting for rule check
    jackson.x = enemy.x - 1;
    jackson.y = enemy.y;
    jackson.actionPoints = 2;
    boolean shot = combat.tryShoot(enemy);
    assert shot : "shoot failed";
    assert enemy.hp < enemy.maxHp : "damage not applied";
    System.out.println("CombatControllerTest OK");
  }
}
