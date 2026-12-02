package com.liink.expedition.expedition;

import com.liink.expedition.event.EventCatalog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

/** Desert expedition graph. {@link #generate(long)} builds a branched route from a seed. */
public class ExpeditionMap {
  private final Map<String, ExpeditionNode> nodes = new LinkedHashMap<>();

  public void add(ExpeditionNode node) {
    nodes.put(node.id, node);
  }

  public void link(String from, String to) {
    ExpeditionNode a = nodes.get(from);
    ExpeditionNode b = nodes.get(to);
    if (a == null || b == null) {
      throw new IllegalArgumentException("Unknown node in link " + from + " -> " + to);
    }
    if (!a.links.contains(to)) {
      a.links.add(to);
    }
    if (!b.links.contains(from)) {
      b.links.add(from);
    }
  }

  public ExpeditionNode get(String id) {
    return nodes.get(id);
  }

  public Collection<ExpeditionNode> all() {
    return nodes.values();
  }

  /** Fuel spent along the cheapest path, or -1 if unreachable. Destination cost is included. */
  public int cheapestFuel(String fromId, String toId) {
    if (get(fromId) == null || get(toId) == null) {
      return -1;
    }
    Map<String, Integer> best = new HashMap<>();
    PriorityQueue<String[]> queue = new PriorityQueue<>(Comparator.comparingInt(a -> Integer.parseInt(a[1])));
    best.put(fromId, 0);
    queue.add(new String[] {fromId, "0"});
    while (!queue.isEmpty()) {
      String[] step = queue.poll();
      String id = step[0];
      int soFar = Integer.parseInt(step[1]);
      if (soFar != best.getOrDefault(id, Integer.MAX_VALUE)) {
        continue;
      }
      if (id.equals(toId)) {
        return soFar;
      }
      for (String nextId : get(id).links) {
        int nextCost = soFar + Math.max(0, get(nextId).fuelCost);
        if (nextCost < best.getOrDefault(nextId, Integer.MAX_VALUE)) {
          best.put(nextId, nextCost);
          queue.add(new String[] {nextId, Integer.toString(nextCost)});
        }
      }
    }
    return -1;
  }

  /**
   * Three columns of choices between camp and extract. Critical path costs 8 fuel; start fuel is
   * 12, so one detour or a dry event still leaves a way home.
   */
  public static ExpeditionMap generate(long seed) {
    Random rng = new Random(seed);
    ExpeditionMap map = new ExpeditionMap();
    ExpeditionNode camp = new ExpeditionNode("camp", NodeType.START, "node.camp", 150, 360, 0);
    camp.visited = true;
    camp.resolved = true;
    map.add(camp);

    List<String> prev = new ArrayList<>();
    prev.add("camp");
    float[] xs = {390f, 640f, 890f};
    int seq = 0;
    List<ExpeditionNode> rolled = new ArrayList<>();
    for (int col = 0; col < 3; col++) {
      List<String> column = new ArrayList<>();
      for (int row = 0; row < 2; row++) {
        String id = "n" + (seq++);
        NodeType type = rollType(rng);
        ExpeditionNode node =
            new ExpeditionNode(id, type, "node.cache", xs[col], row == 0 ? 510f : 210f, 2);
        node.combatTier = col;
        if (type == NodeType.COMBAT) {
          node.titleKey = combatTitle(col);
        } else if (type == NodeType.EVENT) {
          node.eventId = EventCatalog.randomId(rng);
          node.titleKey = EventCatalog.labelKey(node.eventId);
        } else {
          node.titleKey = "node.cache";
        }
        map.add(node);
        rolled.add(node);
        column.add(id);
        String from = prev.get(rng.nextInt(prev.size()));
        map.link(from, id);
      }
      if (rng.nextBoolean()) {
        map.link(prev.get(0), column.get(1));
      }
      if (prev.size() > 1 && rng.nextBoolean()) {
        map.link(prev.get(1), column.get(0));
      }
      prev = column;
    }
    ensureVariety(rolled, rng);
    ExpeditionNode extract = new ExpeditionNode("extract", NodeType.EXIT, "node.extract", 1120, 360, 2);
    map.add(extract);
    map.link(prev.get(0), "extract");
    map.link(prev.get(1), "extract");
    return map;
  }

  private static void ensureVariety(List<ExpeditionNode> rolled, Random rng) {
    int combatAt = -1;
    int eventAt = -1;
    for (int i = 0; i < rolled.size(); i++) {
      if (combatAt < 0 && rolled.get(i).type == NodeType.COMBAT) {
        combatAt = i;
      }
      if (eventAt < 0 && rolled.get(i).type == NodeType.EVENT) {
        eventAt = i;
      }
    }
    if (combatAt < 0) {
      combatAt = 0;
      retitle(rolled.get(0), NodeType.COMBAT, rng);
    }
    if (eventAt < 0 || eventAt == combatAt) {
      int idx = rolled.size() - 1;
      if (idx == combatAt) {
        idx = 1;
      }
      retitle(rolled.get(idx), NodeType.EVENT, rng);
    }
  }

  private static void retitle(ExpeditionNode node, NodeType type, Random rng) {
    node.type = type;
    if (type == NodeType.COMBAT) {
      node.titleKey = combatTitle(node.combatTier);
      node.eventId = "";
    } else if (type == NodeType.EVENT) {
      node.eventId = EventCatalog.randomId(rng);
      node.titleKey = EventCatalog.labelKey(node.eventId);
    }
  }

  private static NodeType rollType(Random rng) {
    int roll = rng.nextInt(10);
    if (roll < 4) {
      return NodeType.COMBAT;
    }
    if (roll < 8) {
      return NodeType.EVENT;
    }
    return NodeType.SCOUT;
  }

  private static String combatTitle(int tier) {
    if (tier <= 0) {
      return "node.skirmish";
    }
    if (tier == 1) {
      return "node.patrol";
    }
    return "node.stronghold";
  }

  /** Fixed route kept for the original smoke screenshot layout. */
  public static ExpeditionMap demoDesertRoute() {
    ExpeditionMap map = new ExpeditionMap();
    map.add(start("camp", "node.camp", 180, 360));
    map.add(event("oasis", "node.oasis", "oasis", 380, 480, 2));
    map.add(combat("ruins", "node.ruins", 0, 380, 240, 2));
    map.add(event("bazaar", "node.bazaar", "bazaar", 620, 360, 2));
    map.add(combat("bunker", "node.bunker", 2, 860, 480, 3));
    map.add(event("tomb", "node.tomb", "tomb", 860, 240, 3));
    ExpeditionNode extract = new ExpeditionNode("extract", NodeType.EXIT, "node.extract", 1100, 360, 2);
    map.add(extract);
    map.link("camp", "oasis");
    map.link("camp", "ruins");
    map.link("oasis", "bazaar");
    map.link("ruins", "bazaar");
    map.link("bazaar", "bunker");
    map.link("bazaar", "tomb");
    map.link("bunker", "extract");
    map.link("tomb", "extract");
    return map;
  }

  private static ExpeditionNode start(String id, String title, float x, float y) {
    ExpeditionNode node = new ExpeditionNode(id, NodeType.START, title, x, y, 0);
    node.visited = true;
    node.resolved = true;
    return node;
  }

  private static ExpeditionNode event(
      String id, String title, String eventId, float x, float y, int fuel) {
    ExpeditionNode node = new ExpeditionNode(id, NodeType.EVENT, title, x, y, fuel);
    node.eventId = eventId;
    return node;
  }

  private static ExpeditionNode combat(
      String id, String title, int tier, float x, float y, int fuel) {
    ExpeditionNode node = new ExpeditionNode(id, NodeType.COMBAT, title, x, y, fuel);
    node.combatTier = tier;
    return node;
  }
}
