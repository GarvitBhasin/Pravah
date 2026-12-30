package com.pravah.Representations;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Objects;
import java.util.UUID;

public record Node(UUID id, String name, NodeType nodeType, JsonNode config) {

  public Node(UUID id, String name, NodeType nodeType, JsonNode config) {
    Objects.requireNonNull(id, "id cannot be null");
    Objects.requireNonNull(name, "name cannot be null");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name cannot be blank");
    }
    Objects.requireNonNull(nodeType, "nodeType cannot be null");
    Objects.requireNonNull(config, "configurations cannot be null");
    if (!config.isObject()) {
      throw new IllegalArgumentException("config must be a JSON object");
    }

    this.id = id;
    this.name = name;
    this.nodeType = nodeType;
    this.config = config.deepCopy();
  }

  public Node(String name, NodeType nodeType, JsonNode config) {
    this(UUID.randomUUID(), name, nodeType, config);
  }

  @Override
  public JsonNode config() {
    return config.deepCopy();
  }
}
