package com.pravah.NodeExecutors.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import org.springframework.stereotype.Component;

@Component
public class ImageGenerationExecutor implements NodeExecutor {

  @Override
  public NodeType getNodeType() {
    return NodeType.IMAGE_GENERATION;
  }

  @Override
  public JsonNode execute(Node node, JsonNode input) {
    return null;
  }
}
