package com.liink.expedition.app;

import com.liink.expedition.expedition.ExpeditionRun;
import com.liink.expedition.meta.CampaignProfile;

/** Camp progress plus the expedition currently on the road. */
public class GameSession {
  public final CampaignProfile campaign = new CampaignProfile();
  public ExpeditionRun run;
  /** Gold just banked (win) or pouch lost (defeat), for the camp banner. */
  public int lastDeltaGold;
  public boolean lastRunWon;
  public boolean showLastResult;

  public void load() {
    campaign.load();
  }

  public void beginNewRun(long seed) {
    run = ExpeditionRun.start(campaign, seed);
    lastDeltaGold = 0;
  }

  public void settleWin() {
    if (run == null) {
      return;
    }
    lastDeltaGold = run.state.gold;
    lastRunWon = true;
    showLastResult = true;
    campaign.gold += run.state.gold;
    campaign.medkits = run.state.medkits;
    campaign.wins++;
    campaign.save();
    run = null;
  }

  public void settleLoss() {
    if (run == null) {
      return;
    }
    lastDeltaGold = run.state.gold;
    lastRunWon = false;
    showLastResult = true;
    campaign.medkits = run.state.medkits;
    campaign.losses++;
    campaign.save();
    run = null;
  }

  public boolean hasActiveRun() {
    return run != null && run.state.runActive && !run.state.runLost && !run.state.runWon;
  }
}
