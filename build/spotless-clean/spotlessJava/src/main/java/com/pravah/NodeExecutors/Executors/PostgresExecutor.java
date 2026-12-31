package com.pravah.NodeExecutors.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import org.springframework.stereotype.Component;

@Component
public class PostgresExecutor implements NodeExecutor {

  @Override
  public NodeType getNodeType() {
    return NodeType.POSTGRES;
  }

  @Override
  public JsonNode execute(Node node, JsonNode input) {
    JsonNode queryNode = node.config().get("query");

    if (queryNode == null || !queryNode.isTextual()) {
      throw new IllegalArgumentException("Invalid query");
    }

    String query = queryNode.asText();

    JsonNode connectorIdNode = node.config().get("connectorId");

    if (connectorIdNode == null || !connectorIdNode.isTextual()) {
      throw new IllegalArgumentException("Invalid connector ID");
    }

    JsonNode maxRowsNode = node.config().get("maxRows");

    if (maxRowsNode == null
        || !maxRowsNode.isIntegralNumber()
        || !maxRowsNode.canConvertToInt()
        || maxRowsNode.asInt() < 0) {
      throw new IllegalArgumentException("Invalid maxRows");
    }

    int maxRows = maxRowsNode.asInt();

    JsonNode returnAffectedRowsNode = node.config().get("returnAffectedRows");

    if (returnAffectedRowsNode == null || !returnAffectedRowsNode.isBoolean()) {
      throw new IllegalArgumentException("Invalid returnAffectedRows");
    }

    boolean returnAffectedRows = returnAffectedRowsNode.asBoolean();

    // find connection details by accessing connections db
    // connect to postgresql db
    // execute query
    // if modification operation check returnAffectedRows to see if we need to return any rows
    // if returnAffectedRows return rows bounded by maxRows
    // if regular select query, return maxRows amount of rows
  }
}
