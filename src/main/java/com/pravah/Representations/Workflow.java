package com.pravah.Representations;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class Workflow {

  private final UUID id;
  private final String name;
  private final Map<Node, Set<Edge>> nodes;
  private final Set<Edge> edges;

  public Workflow(UUID id, String name, Map<Node, Set<Edge>> nodes, Set<Edge> edges) {
    Objects.requireNonNull(id, "id cannot be null");
    Objects.requireNonNull(name, "name cannot be null");
    Objects.requireNonNull(nodes, "nodes cannot be null");
    Objects.requireNonNull(edges, "edges cannot be null");

    if (name.isBlank()) {
      throw new IllegalArgumentException("name cannot be blank");
    }

    if (nodes.isEmpty()) {
      throw new IllegalArgumentException("workflow must contain nodes");
    }

    DAGValidator validator = new DAGValidator(nodes, edges);
    if (!validator.isValidGraph()) {
      throw new IllegalArgumentException("Invalid graph");
    }

    this.id = id;
    this.name = name;
    this.nodes =
        nodes.entrySet().stream()
            .collect(
                java.util.stream.Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
    this.edges = Set.copyOf(edges);
  }

  public Workflow(String name, Map<Node, Set<Edge>> nodes, Set<Edge> edges) {
    this(UUID.randomUUID(), name, nodes, edges);
  }

  public UUID id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Map<Node, Set<Edge>> nodes() {
    return nodes.entrySet().stream()
        .collect(
            java.util.stream.Collectors.toUnmodifiableMap(
                Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
  }

  public Set<Edge> edges() {
    return edges;
  }
}
