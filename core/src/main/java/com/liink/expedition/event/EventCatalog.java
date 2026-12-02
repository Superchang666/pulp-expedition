package com.liink.expedition.event;

import java.util.HashMap;
import java.util.Map;

/** Built-in story beats for the demo route. Later: load from JSON. */
public final class EventCatalog {
  private static final Map<String, StoryEvent> BY_NODE = new HashMap<>();

  static {
    StoryEvent oasis = new StoryEvent("oasis", "event.oasis.title", "event.oasis.body");
    oasis.options.add(new EventOption("sip", "event.oasis.opt.sip", 2, 0, false, "event.oasis.res.sip"));
    oasis.options.add(new EventOption("search", "event.oasis.opt.search", 0, 15, false, "event.oasis.res.search"));
    oasis.options.add(new EventOption("ambush", "event.oasis.opt.ambush", -1, 0, true, "event.oasis.res.ambush"));
    BY_NODE.put("oasis", oasis);

    StoryEvent bazaar = new StoryEvent("bazaar", "event.bazaar.title", "event.bazaar.body");
    bazaar.options.add(new EventOption("buy", "event.bazaar.opt.buy", 3, -10, false, "event.bazaar.res.buy"));
    bazaar.options.add(new EventOption("trade", "event.bazaar.opt.trade", 0, 8, false, "event.bazaar.res.trade"));
    bazaar.options.add(new EventOption("leave", "event.bazaar.opt.leave", 0, 0, false, "event.bazaar.res.leave"));
    BY_NODE.put("bazaar", bazaar);

    StoryEvent tomb = new StoryEvent("tomb", "event.tomb.title", "event.tomb.body");
    tomb.options.add(new EventOption("enter", "event.tomb.opt.enter", -1, 25, true, "event.tomb.res.enter"));
    tomb.options.add(new EventOption("seal", "event.tomb.opt.seal", 0, 5, false, "event.tomb.res.seal"));
    tomb.options.add(new EventOption("mark", "event.tomb.opt.mark", 1, 0, false, "event.tomb.res.mark"));
    BY_NODE.put("tomb", tomb);
  }

  private EventCatalog() {}

  public static StoryEvent forNode(String nodeId) {
    return BY_NODE.get(nodeId);
  }
}
