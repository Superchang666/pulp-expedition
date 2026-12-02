package com.liink.expedition.meta;

import java.util.ArrayList;
import java.util.List;

/** Original cast for a run. Not borrowed from any commercial title. */
public final class CrewRoster {
  private CrewRoster() {}

  public static List<CrewMember> forRun(boolean includeOtto) {
    List<CrewMember> party = new ArrayList<>();
    party.add(new CrewMember("reed", "crew.reed", 10, 3, 5));
    party.add(new CrewMember("mara", "crew.mara", 8, 4, 3));
    if (includeOtto) {
      party.add(new CrewMember("otto", "crew.otto", 12, 4, 2));
    }
    return party;
  }
}
