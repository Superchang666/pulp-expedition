package com.liink.expedition.event;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Hand-written desert events. Each generated route draws from this pool. */
public final class EventCatalog {
  private static final Map<String, StoryEvent> BY_ID = new LinkedHashMap<>();
  private static final Map<String, String> LABELS = new LinkedHashMap<>();

  static {
    add(oasis(), "node.oasis");
    add(bazaar(), "node.bazaar");
    add(tomb(), "node.tomb");
    add(wreck(), "node.wreck");
    add(storm(), "node.storm");
    add(traveler(), "node.well");
    add(mine(), "node.mine");
    add(dump(), "node.dump");
  }

  private EventCatalog() {}

  public static StoryEvent byId(String id) {
    return BY_ID.get(id);
  }

  public static String labelKey(String eventId) {
    return LABELS.getOrDefault(eventId, "node.cache");
  }

  public static String randomId(Random rng) {
    List<String> ids = new ArrayList<>(BY_ID.keySet());
    return ids.get(rng.nextInt(ids.size()));
  }

  public static boolean has(String id) {
    return BY_ID.containsKey(id);
  }

  private static void add(StoryEvent event, String labelKey) {
    BY_ID.put(event.id, event);
    LABELS.put(event.id, labelKey);
  }

  private static StoryEvent oasis() {
    StoryEvent event = new StoryEvent("oasis", "event.oasis.title", "event.oasis.body");
    event.options.add(new EventOption("sip", "event.oasis.opt.sip", 2, 0, false, "event.oasis.res.sip"));
    event.options.add(new EventOption("search", "event.oasis.opt.search", 0, 15, false, "event.oasis.res.search"));
    event.options.add(new EventOption("ambush", "event.oasis.opt.ambush", -1, 0, true, "event.oasis.res.ambush"));
    return event;
  }

  private static StoryEvent bazaar() {
    StoryEvent event = new StoryEvent("bazaar", "event.bazaar.title", "event.bazaar.body");
    event.options.add(new EventOption("buy", "event.bazaar.opt.buy", 3, -10, false, "event.bazaar.res.buy"));
    event.options.add(new EventOption("trade", "event.bazaar.opt.trade", 0, 8, false, "event.bazaar.res.trade"));
    event.options.add(new EventOption("leave", "event.bazaar.opt.leave", 0, 0, false, "event.bazaar.res.leave"));
    return event;
  }

  private static StoryEvent tomb() {
    StoryEvent event = new StoryEvent("tomb", "event.tomb.title", "event.tomb.body");
    event.options.add(new EventOption("enter", "event.tomb.opt.enter", -1, 25, true, "event.tomb.res.enter"));
    event.options.add(new EventOption("seal", "event.tomb.opt.seal", 0, 5, false, "event.tomb.res.seal"));
    event.options.add(new EventOption("mark", "event.tomb.opt.mark", 1, 0, false, "event.tomb.res.mark"));
    return event;
  }

  private static StoryEvent wreck() {
    StoryEvent event = new StoryEvent("wreck", "event.wreck.title", "event.wreck.body");
    event.options.add(new EventOption("strip", "event.wreck.opt.strip", 1, 10, false, "event.wreck.res.strip"));
    event.options.add(new EventOption("repair", "event.wreck.opt.repair", 3, -8, false, "event.wreck.res.repair"));
    event.options.add(new EventOption("ignore", "event.wreck.opt.ignore", 0, 0, false, "event.wreck.res.ignore"));
    return event;
  }

  private static StoryEvent storm() {
    StoryEvent event = new StoryEvent("storm", "event.storm.title", "event.storm.body");
    event.options.add(new EventOption("wait", "event.storm.opt.wait", -1, 0, false, "event.storm.res.wait"));
    event.options.add(new EventOption("push", "event.storm.opt.push", -2, 0, true, "event.storm.res.push"));
    event.options.add(
        new EventOption("shelter", "event.storm.opt.shelter", 0, 0, false, "event.storm.res.shelter", 2, 0));
    return event;
  }

  private static StoryEvent traveler() {
    StoryEvent event = new StoryEvent("traveler", "event.traveler.title", "event.traveler.body");
    event.options.add(
        new EventOption("share", "event.traveler.opt.share", 0, 18, false, "event.traveler.res.share", 0, -1));
    event.options.add(new EventOption("water", "event.traveler.opt.water", -1, 8, false, "event.traveler.res.water"));
    event.options.add(new EventOption("pass", "event.traveler.opt.pass", 0, 0, false, "event.traveler.res.pass"));
    return event;
  }

  private static StoryEvent mine() {
    StoryEvent event = new StoryEvent("mine", "event.mine.title", "event.mine.body");
    event.options.add(new EventOption("slow", "event.mine.opt.slow", 0, 6, false, "event.mine.res.slow"));
    event.options.add(new EventOption("rush", "event.mine.opt.rush", -2, 14, false, "event.mine.res.rush"));
    event.options.add(new EventOption("fight", "event.mine.opt.fight", 0, 0, true, "event.mine.res.fight"));
    return event;
  }

  private static StoryEvent dump() {
    StoryEvent event = new StoryEvent("dump", "event.dump.title", "event.dump.body");
    event.options.add(new EventOption("take", "event.dump.opt.take", 4, 0, true, "event.dump.res.take"));
    event.options.add(new EventOption("skim", "event.dump.opt.skim", 1, 0, false, "event.dump.res.skim"));
    event.options.add(
        new EventOption("kit", "event.dump.opt.kit", 0, 0, false, "event.dump.res.kit", 0, 1));
    return event;
  }
}
