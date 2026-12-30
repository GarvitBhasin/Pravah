package com.pravah.NodeExecutors.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import org.springframework.stereotype.Component;

@Component
public class GmailFetchExecutor implements NodeExecutor {

  @Override
  public NodeType getNodeType() {
    return NodeType.GMAIL_FETCH;
  }

  @Override
  public JsonNode execute(Node node, JsonNode input) {
    return null;
  }
}
