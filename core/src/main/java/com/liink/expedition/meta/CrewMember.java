package com.liink.expedition.meta;

/** One expedition fighter. HP carries across fights in a single run. */
public class CrewMember {
  public final String id;
  public final String nameKey;
  public final int maxHp;
  public final int attackDamage;
  public final int attackRange;
  public int hp;
  public boolean alive = true;

  public CrewMember(String id, String nameKey, int maxHp, int attackDamage, int attackRange) {
    this.id = id;
    this.nameKey = nameKey;
    this.maxHp = maxHp;
    this.hp = maxHp;
    this.attackDamage = attackDamage;
    this.attackRange = attackRange;
  }

  public void fullHeal() {
    hp = maxHp;
    alive = true;
  }

  public void heal(int amount) {
    if (!alive || amount <= 0) {
      return;
    }
    hp = Math.min(maxHp, hp + amount);
  }
}
