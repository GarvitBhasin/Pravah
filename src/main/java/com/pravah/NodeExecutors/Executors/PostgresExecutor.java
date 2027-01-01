package com.pravah.NodeExecutors.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pravah.Connections.Postgres.PostgresConnection;
import com.pravah.Connections.Postgres.PostgresConnectionService;
import com.pravah.Connections.Security.EncryptionService;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PostgresExecutor implements NodeExecutor {

  private final PostgresConnectionService connectionService;
  private final EncryptionService encryptor;
  private final ObjectMapper mapper;

  public PostgresExecutor(
      PostgresConnectionService connectionService,
      EncryptionService encryptor,
      ObjectMapper mapper) {

    this.connectionService =
        Objects.requireNonNull(connectionService, "connectionService cannot be null");
    this.encryptor = Objects.requireNonNull(encryptor, "encryptor cannot be null");
    this.mapper = Objects.requireNonNull(mapper, "mapper cannot be null");
  }

  @Override
  public NodeType getNodeType() {
    return NodeType.POSTGRES;
  }

  @Override
  public JsonNode execute(Node node, JsonNode input) {

    JsonNode config = node.config();

    // Validate query
    JsonNode queryNode = config.get("query");

    if (queryNode == null || !queryNode.isTextual() || queryNode.asText().isBlank()) {
      throw new IllegalArgumentException("Invalid query");
    }

    String query = queryNode.asText();

    // Validate connection ID
    JsonNode connectorIdNode = config.get("connectorId");

    if (connectorIdNode == null
        || !connectorIdNode.isTextual()
        || connectorIdNode.asText().isBlank()) {
      throw new IllegalArgumentException("Invalid connector ID");
    }

    UUID connectionId;

    try {
      connectionId = UUID.fromString(connectorIdNode.asText());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid connector ID", e);
    }

    // Validate maxRows
    JsonNode maxRowsNode = config.get("maxRows");

    if (maxRowsNode == null
        || !maxRowsNode.isIntegralNumber()
        || !maxRowsNode.canConvertToInt()
        || maxRowsNode.asInt() < 0) {
      throw new IllegalArgumentException("Invalid maxRows");
    }

    int maxRows = maxRowsNode.asInt();

    // Validate returnAffectedRows
    JsonNode returnAffectedRowsNode = config.get("returnAffectedRows");

    if (returnAffectedRowsNode == null || !returnAffectedRowsNode.isBoolean()) {
      throw new IllegalArgumentException("Invalid returnAffectedRows");
    }

    boolean returnAffectedRows = returnAffectedRowsNode.asBoolean();

    // Validate SQL parameters
    JsonNode parameters = config.get("parameters");

    if (parameters != null && !parameters.isArray()) {
      throw new IllegalArgumentException("SQL parameters must be an array");
    }

    // Retrieve saved connection
    PostgresConnection savedConnection = connectionService.getConnection(connectionId);

    // Decrypt saved password
    String password = encryptor.decrypt(savedConnection.getEncryptedPassword());

    // Construct external PostgreSQL connection URL
    String url =
        String.format(
            "jdbc:postgresql://%s:%d/%s",
            savedConnection.getHost(),
            savedConnection.getPort(),
            savedConnection.getDatabaseName());

    // Connect and execute query
    try (java.sql.Connection connection =
            DriverManager.getConnection(url, savedConnection.getUsername(), password);
        PreparedStatement statement = connection.prepareStatement(query)) {

      statement.setMaxRows(maxRows);

      // Bind positional SQL parameters
      if (parameters != null) {
        for (int i = 0; i < parameters.size(); i++) {
          bindParameter(statement, i + 1, parameters.get(i));
        }
      }

      ObjectNode output = mapper.createObjectNode();

      boolean hasResultSet = statement.execute();

      if (hasResultSet) {
        // SELECT queries and queries using RETURNING
        try (ResultSet resultSet = statement.getResultSet()) {
          output.set("rows", readRows(resultSet));
        }
      } else if (returnAffectedRows) {
        // INSERT, UPDATE and DELETE without RETURNING
        output.put("rowsAffected", statement.getUpdateCount());
      }

      return output;

    } catch (SQLException e) {
      throw new IllegalStateException("Failed to execute PostgreSQL query: " + e.getMessage(), e);
    }
  }

  private ArrayNode readRows(ResultSet resultSet) throws SQLException {

    ArrayNode rows = mapper.createArrayNode();

    ResultSetMetaData metadata = resultSet.getMetaData();
    int columnCount = metadata.getColumnCount();

    while (resultSet.next()) {

      ObjectNode row = mapper.createObjectNode();

      for (int i = 1; i <= columnCount; i++) {

        String columnName = metadata.getColumnLabel(i);
        Object value = resultSet.getObject(i);

        if (value == null) {
          row.putNull(columnName);
        } else {
          row.putPOJO(columnName, value);
        }
      }

      rows.add(row);
    }

    return rows;
  }

  private void bindParameter(PreparedStatement statement, int index, JsonNode parameter)
      throws SQLException {

    if (parameter == null || parameter.isNull()) {
      statement.setObject(index, null);
    } else if (parameter.isTextual()) {
      statement.setString(index, parameter.asText());
    } else if (parameter.isBoolean()) {
      statement.setBoolean(index, parameter.asBoolean());
    } else if (parameter.isIntegralNumber()) {
      statement.setLong(index, parameter.asLong());
    } else if (parameter.isFloatingPointNumber()) {
      statement.setBigDecimal(index, parameter.decimalValue());
    } else {
      throw new IllegalArgumentException("Unsupported SQL parameter type at position " + index);
    }
  }
}
