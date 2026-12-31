package com.pravah.Representations;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class DAGValidator {

  private final Map<Node, Set<Edge>> nodes;
  private final Set<Edge> edges;

  public DAGValidator(Map<Node, Set<Edge>> nodes, Set<Edge> edges) {
    Objects.requireNonNull(nodes, "nodes cannot be null");
    Objects.requireNonNull(edges, "edges cannot be null");

    this.nodes =
        nodes.entrySet().stream()
            .collect(
                java.util.stream.Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
    this.edges = Set.copyOf(edges);
  }

  public boolean isValidGraph() {
    return false;
  }
}
