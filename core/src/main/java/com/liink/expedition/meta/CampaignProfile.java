package com.liink.expedition.meta;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Progress that survives a single expedition: banked gold, medkits, recruit, record.
 * Stored in the same preferences file as the language choice.
 */
public class CampaignProfile {
  public static final String PREFS = "pulp_expedition";
  public static final int MEDKIT_PRICE = 12;
  public static final int RECRUIT_PRICE = 36;

  public int gold;
  public int medkits = 1;
  public boolean ottoRecruited;
  public int wins;
  public int losses;

  public void load() {
    if (Gdx.app == null) {
      return;
    }
    try {
      Preferences prefs = Gdx.app.getPreferences(PREFS);
      gold = prefs.getInteger("gold", 0);
      medkits = prefs.getInteger("medkits", 1);
      ottoRecruited = prefs.getBoolean("otto", false);
      wins = prefs.getInteger("wins", 0);
      losses = prefs.getInteger("losses", 0);
    } catch (Exception e) {
      Gdx.app.error("CampaignProfile", "Could not read campaign, using defaults", e);
    }
  }

  public void save() {
    if (Gdx.app == null) {
      return;
    }
    Preferences prefs = Gdx.app.getPreferences(PREFS);
    prefs.putInteger("gold", Math.max(0, gold));
    prefs.putInteger("medkits", Math.max(0, medkits));
    prefs.putBoolean("otto", ottoRecruited);
    prefs.putInteger("wins", wins);
    prefs.putInteger("losses", losses);
    prefs.flush();
  }

  public boolean buyMedkit() {
    if (gold < MEDKIT_PRICE) {
      return false;
    }
    gold -= MEDKIT_PRICE;
    medkits++;
    save();
    return true;
  }

  public boolean recruitOtto() {
    if (ottoRecruited || gold < RECRUIT_PRICE) {
      return false;
    }
    gold -= RECRUIT_PRICE;
    ottoRecruited = true;
    save();
    return true;
  }
}
