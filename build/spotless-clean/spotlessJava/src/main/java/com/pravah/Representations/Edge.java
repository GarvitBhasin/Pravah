package com.pravah.Representations;

import java.util.Objects;
import java.util.UUID;

public record Edge(UUID id, Node sourceNode, Node targetNode) {
  public Edge {
    Objects.requireNonNull(id, "id cannot be null");
    Objects.requireNonNull(sourceNode, "sourceNode cannot be null");
    Objects.requireNonNull(targetNode, "targetNode cannot be null");
  }

  public Edge(Node sourceNode, Node targetNode) {
    this(UUID.randomUUID(), sourceNode, targetNode);
  }
}
