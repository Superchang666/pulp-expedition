package com.liink.expedition.combat;

public class Unit {
  public final String id;
  public final String name;
  public final Team team;
  public int x;
  public int y;
  public int hp;
  public final int maxHp;
  public int actionPoints;
  public final int maxActionPoints;
  public final int moveCost;
  public final int attackCost;
  public final int attackRange;
  public final int attackDamage;
  public boolean alive = true;

  public Unit(
      String id,
      String name,
      Team team,
      int x,
      int y,
      int maxHp,
      int maxActionPoints,
      int moveCost,
      int attackCost,
      int attackRange,
      int attackDamage) {
    this.id = id;
    this.name = name;
    this.team = team;
    this.x = x;
    this.y = y;
    this.maxHp = maxHp;
    this.hp = maxHp;
    this.maxActionPoints = maxActionPoints;
    this.actionPoints = maxActionPoints;
    this.moveCost = moveCost;
    this.attackCost = attackCost;
    this.attackRange = attackRange;
    this.attackDamage = attackDamage;
  }

  public void refreshTurn() {
    if (alive) {
      actionPoints = maxActionPoints;
    }
  }

  public boolean canAct() {
    return alive && actionPoints > 0;
  }

  public void takeDamage(int amount) {
    hp = Math.max(0, hp - amount);
    if (hp == 0) {
      alive = false;
      actionPoints = 0;
    }
  }
}
