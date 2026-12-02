package com.liink.expedition.sim;

import com.liink.expedition.event.EventCatalog;
import com.liink.expedition.expedition.ExpeditionMap;
import com.liink.expedition.expedition.ExpeditionNode;
import com.liink.expedition.expedition.ExpeditionRun;
import com.liink.expedition.expedition.NodeType;
import com.liink.expedition.meta.CampaignProfile;
import com.liink.expedition.meta.RunState;

/** Headless checks for a finishable expedition. Run via {@code :core:playableLoopTest}. */
public final class PlayableLoopTest {
  private PlayableLoopTest() {}

  public static void main(String[] args) {
    checkRoutes();
    checkMedkitAndShop();
    checkCombatGate();
    System.out.println("PlayableLoopTest OK");
  }

  private static void checkRoutes() {
    for (int seed = 1; seed <= 40; seed++) {
      ExpeditionMap map = ExpeditionMap.generate(seed);
      int fuel = map.cheapestFuel("camp", "extract");
      if (fuel < 0 || fuel > RunState.START_FUEL) {
        throw new AssertionError("seed " + seed + " extract fuel " + fuel);
      }
      boolean combat = false;
      boolean event = false;
      for (ExpeditionNode node : map.all()) {
        if (node.type == NodeType.COMBAT) {
          combat = true;
        }
        if (node.type == NodeType.EVENT) {
          event = true;
          if (!EventCatalog.has(node.eventId)) {
            throw new AssertionError("missing event " + node.eventId);
          }
        }
      }
      if (!combat || !event) {
        throw new AssertionError("seed " + seed + " missing combat or event");
      }
    }
  }

  private static void checkMedkitAndShop() {
    CampaignProfile profile = new CampaignProfile();
    profile.gold = 50;
    profile.medkits = 1;
    if (!profile.buyMedkit() || profile.medkits != 2 || profile.gold != 38) {
      throw new AssertionError("medkit shop");
    }
    if (!profile.recruitOtto() || !profile.ottoRecruited) {
      throw new AssertionError("recruit");
    }
    ExpeditionRun run = ExpeditionRun.start(profile, 7L);
    if (run.party.size() != 3) {
      throw new AssertionError("expected Otto in the party");
    }
    if (run.state.medkits != 2) {
      throw new AssertionError("medkits not carried into the run");
    }
    run.party.get(0).hp = 2;
    if (!"expedition.healed".equals(run.useMedkit())) {
      throw new AssertionError("medkit should heal");
    }
    if (run.party.get(0).hp != 7 || run.state.medkits != 1) {
      throw new AssertionError("heal amount");
    }
    run.party.get(0).hp = run.party.get(0).maxHp;
    run.party.get(1).hp = run.party.get(1).maxHp;
    run.party.get(2).hp = run.party.get(2).maxHp;
    if (!"expedition.no_wound".equals(run.useMedkit())) {
      throw new AssertionError("no wound");
    }
  }

  private static void checkCombatGate() {
    CampaignProfile profile = new CampaignProfile();
    for (int seed = 1; seed <= 40; seed++) {
      ExpeditionRun run = ExpeditionRun.start(profile, seed);
      ExpeditionNode fight = null;
      for (String id : run.current().links) {
        ExpeditionNode next = run.map.get(id);
        if (next.type == NodeType.COMBAT) {
          fight = next;
          break;
        }
      }
      if (fight == null) {
        continue;
      }
      if (!run.travelTo(fight)) {
        throw new AssertionError("could not enter fight");
      }
      for (String id : fight.links) {
        if (run.canTravelTo(run.map.get(id))) {
          throw new AssertionError("left a fight without winning");
        }
      }
      fight.resolved = true;
      if (run.mustFinishCombat()) {
        throw new AssertionError("resolved fight should open the road");
      }
      return;
    }
    throw new AssertionError("no camp-adjacent combat in seeds 1-40");
  }
}
