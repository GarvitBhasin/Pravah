package com.pravah.Orchestration;

import com.pravah.Representations.Edge;
import com.pravah.Representations.Node;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class DAGValidator {

  private final Map<Node, Set<Edge>> graph;
  private final Set<Edge> edges;

  public DAGValidator(Map<Node, Set<Edge>> graph, Set<Edge> edges) {
    Objects.requireNonNull(graph, "graph cannot be null");
    Objects.requireNonNull(edges, "edges cannot be null");

    this.graph =
        graph.entrySet().stream()
            .collect(
                java.util.stream.Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
    this.edges = Set.copyOf(edges);
  }

  public boolean isValidGraph() {

    if (!hasConsistentEdges()) return false;

    for (Edge edge : edges) {
      if (!graph.keySet().contains(edge.sourceNode())
          || !graph.keySet().contains(edge.targetNode())) {
        return false;
      }
    }

    Set<Node> visited = new HashSet<>();
    Set<Node> completed = new HashSet<>();

    for (Node node : graph.keySet()) {
      if (!isNotCycle(node, visited, completed)) {
        return false;
      }
    }

    return true;
  }

  private boolean isNotCycle(Node node, Set<Node> visited, Set<Node> completed) {
    if (completed.contains(node)) return true;
    if (!visited.add(node)) return false;

    Set<Edge> outgoingEdges = graph.get(node);

    for (Edge edge : outgoingEdges) {
      boolean result = isNotCycle(edge.targetNode(), visited, completed);
      if (!result) return false;
    }

    visited.remove(node);
    completed.add(node);

    return true;
  }

  private boolean hasConsistentEdges() {
    Set<Edge> graphEdges = new HashSet<>();

    for (Map.Entry<Node, Set<Edge>> entry : graph.entrySet()) {

      Node sourceNode = entry.getKey();

      for (Edge edge : entry.getValue()) {

        // Ensure the edge is stored under its actual source node
        if (!edge.sourceNode().equals(sourceNode)) {
          return false;
        }

        graphEdges.add(edge);
      }
    }

    return graphEdges.equals(edges);
  }
}
