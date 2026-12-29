package com.pravah.executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.workflows.node.Node;
import com.pravah.workflows.node.NodeType;

public interface NodeExecutor {
    NodeType getNodeType();

    JsonNode execute(Node node, JsonNode input);
}
