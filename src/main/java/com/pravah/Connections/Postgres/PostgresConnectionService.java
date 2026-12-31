package com.pravah.Connections.Postgres;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pravah.Connections.Security.EncryptionService;
import java.sql.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class PostgresConnectionService {

  private final PostgresConnectionRepository repository;
  private final EncryptionService encryptor;
  private final ObjectMapper mapper;

  public PostgresConnectionService(
      PostgresConnectionRepository repository, EncryptionService encryptor, ObjectMapper mapper) {
    Objects.requireNonNull(repository, "repository cannot be null");
    Objects.requireNonNull(encryptor, "encryptor cannot be null");

    this.repository = repository;
    this.encryptor = encryptor;
    this.mapper = mapper;
  }

  public JsonNode executeQuery(
      UUID connectionId,
      String query,
      JsonNode parameters,
      int maxRows,
      boolean returnAffectedRows) {

    // Find the saved connection in Pravah's database
    PostgresConnection savedConnection =
        repository
            .findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("PostgreSQL connection not found"));

    // Decrypt the saved password
    String password = encryptor.decrypt(savedConnection.getEncryptedPassword());

    // Construct the external PostgreSQL connection URL
    String url =
        String.format(
            "jdbc:postgresql://%s:%d/%s",
            savedConnection.getHost(), savedConnection.getPort(), savedConnection.getDatabaseName());

    // Connect to the external PostgreSQL database and execute the query
    try (java.sql.Connection connection =
            DriverManager.getConnection(url, savedConnection.getUsername(), password);
        PreparedStatement statement = connection.prepareStatement(query)) {
      statement.setMaxRows(maxRows);

      if (parameters != null && parameters.isArray()) {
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
        // INSERT, UPDATE and DELETE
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

  public PostgresConnection createConnection(
      String connectionName,
      String host,
      int port,
      String databaseName,
      String username,
      String password) {
    String encryptedPassword = encryptor.encrypt(password);

    PostgresConnection connection =
        new PostgresConnection(
            connectionName, databaseName, host, port, username, encryptedPassword);

    return repository.save(connection);
  }

  public List<PostgresConnection> getConnections() {
    return repository.findAll();
  }

  public PostgresConnection editConnection(UUID connectionId, String field, JsonNode editingValue) {
    PostgresConnection old =
        repository
            .findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("PostgreSQL connection not found"));

    Objects.requireNonNull(editingValue, "Editing value cannot be null");

    String connectionName = old.getConnectionName();
    String databaseName = old.getDatabaseName();
    String host = old.getHost();
    int port = old.getPort();
    String username = old.getUsername();
    String encryptedPassword = old.getEncryptedPassword();

    switch (field) {
      case "connectionName" -> connectionName = editingValue.asText();
      case "databaseName" -> databaseName = editingValue.asText();
      case "host" -> host = editingValue.asText();
      case "port" -> {
        if (!editingValue.canConvertToInt()) {
          throw new IllegalArgumentException("Port must be an integer");
        }
        port = editingValue.asInt();
      }
      case "username" -> username = editingValue.asText();
      case "password" -> encryptedPassword = encryptor.encrypt(editingValue.asText());
      default -> throw new IllegalArgumentException("Invalid connection field");
    }

    PostgresConnection updated =
        new PostgresConnection(
            connectionName, databaseName, host, port, username, encryptedPassword);

    return repository.save(updated);
  }

  public void deleteConnection(UUID connectionId) {
    if (!repository.existsById(connectionId)) {
      throw new IllegalArgumentException("PostgreSQL connection not found");
    }

    repository.deleteById(connectionId);
  }
}
