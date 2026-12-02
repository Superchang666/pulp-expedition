package com.liink.expedition.app;

import com.liink.expedition.expedition.ExpeditionRun;

/** Holds the active expedition between screens. */
public class GameSession {
  public ExpeditionRun run;

  public void beginNewRun() {
    run = ExpeditionRun.startDemo();
  }

  public void clear() {
    run = null;
  }

  public boolean hasActiveRun() {
    return run != null && run.state.runActive && !run.state.runLost && !run.state.runWon;
  }
}
