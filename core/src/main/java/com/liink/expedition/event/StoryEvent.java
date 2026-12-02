package com.liink.expedition.event;

import java.util.ArrayList;
import java.util.List;

public class StoryEvent {
  public final String id;
  public final String titleKey;
  public final String bodyKey;
  public final List<EventOption> options = new ArrayList<>();

  public StoryEvent(String id, String titleKey, String bodyKey) {
    this.id = id;
    this.titleKey = titleKey;
    this.bodyKey = bodyKey;
  }
}
