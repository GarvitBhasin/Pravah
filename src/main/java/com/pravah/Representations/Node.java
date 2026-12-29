package com.pravah.workflows.node;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Objects;
import java.util.UUID;

public class Node {

    private final UUID id;
    private final String name;
    private final NodeType nodeType;
    private final JsonNode config;

    public Node (UUID id, String name, NodeType nodeType, JsonNode config) {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(name, "name cannot be null");
        Objects.requireNonNull(nodeType, "nodeType cannot be null");
        Objects.requireNonNull(config, "configurations cannot be null");
        Objects.requireNonNull(id, "id cannot be null");

        this.id = id;
        this.name = name;
        this.nodeType = nodeType;
        this.config = config;
    }
}
