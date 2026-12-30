package com.pravah.NodeExecutors;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;

public interface NodeExecutor {
  NodeType getNodeType();

  JsonNode execute(Node node, JsonNode input);
}
