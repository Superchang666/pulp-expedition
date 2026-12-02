package com.liink.expedition.expedition;

import com.liink.expedition.meta.CampaignProfile;
import com.liink.expedition.meta.CrewMember;
import com.liink.expedition.meta.CrewRoster;
import com.liink.expedition.meta.RunState;
import java.util.ArrayList;
import java.util.List;

public class ExpeditionRun {
  public final RunState state;
  public final ExpeditionMap map;
  public final List<CrewMember> party;
  public String currentNodeId;
  /** Tier used by the next combat screen. */
  public int nextCombatTier;

  public ExpeditionRun(RunState state, ExpeditionMap map, List<CrewMember> party, String startId) {
    this.state = state;
    this.map = map;
    this.party = party;
    this.currentNodeId = startId;
  }

  public static ExpeditionRun start(CampaignProfile profile, long seed) {
    RunState state = RunState.fresh();
    state.seed = seed;
    state.medkits = profile.medkits;
    ExpeditionMap map = ExpeditionMap.generate(seed);
    List<CrewMember> party = CrewRoster.forRun(profile.ottoRecruited);
    return new ExpeditionRun(state, map, party, "camp");
  }

  public ExpeditionNode current() {
    return map.get(currentNodeId);
  }

  public int livingCount() {
    int count = 0;
    for (CrewMember member : party) {
      if (member.alive && member.hp > 0) {
        count++;
      }
    }
    return count;
  }

  public boolean canTravelTo(ExpeditionNode target) {
    if (state.runLost || state.runWon || !state.runActive) {
      return false;
    }
    if (mustFinishCombat()) {
      return false;
    }
    ExpeditionNode here = current();
    if (here == null || target == null) {
      return false;
    }
    if (!here.links.contains(target.id)) {
      return false;
    }
    return state.fuel >= target.fuelCost;
  }

  public boolean mustFinishCombat() {
    ExpeditionNode here = current();
    return here != null && here.type == NodeType.COMBAT && !here.resolved;
  }

  public boolean travelTo(ExpeditionNode target) {
    if (!canTravelTo(target)) {
      return false;
    }
    if (!state.spendFuel(target.fuelCost)) {
      return false;
    }
    currentNodeId = target.id;
    target.visited = true;
    return true;
  }

  public boolean isStranded() {
    if (!state.runActive || state.runWon || state.runLost || mustFinishCombat()) {
      return false;
    }
    ExpeditionNode here = current();
    if (here == null) {
      return true;
    }
    for (String id : here.links) {
      ExpeditionNode next = map.get(id);
      if (next != null && state.fuel >= next.fuelCost) {
        return false;
      }
    }
    return true;
  }

  public void healAll(int amount) {
    for (CrewMember member : party) {
      member.heal(amount);
    }
  }

  /** @return i18n key describing the outcome */
  public String useMedkit() {
    if (state.medkits <= 0) {
      return "expedition.no_medkit";
    }
    CrewMember worst = null;
    int missing = 0;
    for (CrewMember member : party) {
      if (!member.alive) {
        continue;
      }
      int gap = member.maxHp - member.hp;
      if (gap > missing) {
        missing = gap;
        worst = member;
      }
    }
    if (worst == null || missing <= 0) {
      return "expedition.no_wound";
    }
    state.medkits--;
    worst.heal(5);
    return "expedition.healed";
  }

  public void applyCombatant(String id, int hp, boolean alive) {
    for (CrewMember member : party) {
      if (member.id.equals(id)) {
        member.hp = Math.max(0, hp);
        member.alive = alive && member.hp > 0;
        if (!member.alive) {
          member.hp = 0;
        }
        return;
      }
    }
  }

  public List<CrewMember> livingParty() {
    List<CrewMember> living = new ArrayList<>();
    for (CrewMember member : party) {
      if (member.alive && member.hp > 0) {
        living.add(member);
      }
    }
    return living;
  }
}
