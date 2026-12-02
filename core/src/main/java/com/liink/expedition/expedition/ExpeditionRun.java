package com.liink.expedition.expedition;

import com.liink.expedition.meta.RunState;

public class ExpeditionRun {
  public final RunState state;
  public final ExpeditionMap map;
  public String currentNodeId;
  public String pendingEventId;

  public ExpeditionRun(RunState state, ExpeditionMap map, String startId) {
    this.state = state;
    this.map = map;
    this.currentNodeId = startId;
  }

  public static ExpeditionRun startDemo() {
    ExpeditionMap map = ExpeditionMap.demoDesertRoute();
    return new ExpeditionRun(RunState.fresh(), map, "camp");
  }

  public ExpeditionNode current() {
    return map.get(currentNodeId);
  }

  public boolean canTravelTo(ExpeditionNode target) {
    if (state.runLost || state.runWon || !state.runActive) {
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
}
