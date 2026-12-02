package com.liink.expedition.expedition;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Hand-authored desert expedition graph (procedural generation comes later). */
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

  public static ExpeditionMap demoDesertRoute() {
    ExpeditionMap map = new ExpeditionMap();
    map.add(new ExpeditionNode("camp", NodeType.START, "node.camp", 180, 360, 0));
    map.add(new ExpeditionNode("oasis", NodeType.EVENT, "node.oasis", 380, 480, 2));
    map.add(new ExpeditionNode("ruins", NodeType.COMBAT, "node.ruins", 380, 240, 2));
    map.add(new ExpeditionNode("bazaar", NodeType.EVENT, "node.bazaar", 620, 360, 2));
    map.add(new ExpeditionNode("bunker", NodeType.COMBAT, "node.bunker", 860, 480, 3));
    map.add(new ExpeditionNode("tomb", NodeType.EVENT, "node.tomb", 860, 240, 3));
    map.add(new ExpeditionNode("extract", NodeType.EXIT, "node.extract", 1100, 360, 2));
    map.link("camp", "oasis");
    map.link("camp", "ruins");
    map.link("oasis", "bazaar");
    map.link("ruins", "bazaar");
    map.link("bazaar", "bunker");
    map.link("bazaar", "tomb");
    map.link("bunker", "extract");
    map.link("tomb", "extract");
    map.get("camp").visited = true;
    return map;
  }
}
