package com.liink.expedition.combat;

/**
 * Lightweight smoke checks without OpenGL.
 * Uses a tiny stub text provider via reflection-free fake: English keys inlined by constructing
 * with a mock that won't work — instead we only verify board geometry helpers here.
 *
 * Full combat+i18n is covered by running {@code :lwjgl3:run}.
 */
public final class CombatControllerTest {
  private CombatControllerTest() {}

  public static void main(String[] args) {
    CombatBoard board = CombatBoard.demoSkirmish();
    assert board.units.size() == 4 : "expected 4 units";
    assert board.map.width == 12 && board.map.height == 8 : "unexpected map size";
    Unit jackson = board.living(Team.PLAYER).get(0);
    assert jackson.alive && jackson.maxActionPoints == 2 : "player unit invalid";
    System.out.println("CombatControllerTest OK (board smoke)");
  }
}
