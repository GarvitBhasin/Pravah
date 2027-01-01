package com.pravah.Connections.Postgres;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.Connections.Security.EncryptionService;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PostgresConnectionService {

  private final PostgresConnectionRepository repository;
  private final EncryptionService encryptor;

  public PostgresConnectionService(
      PostgresConnectionRepository repository, EncryptionService encryptor) {

    this.repository = Objects.requireNonNull(repository, "repository cannot be null");
    this.encryptor = Objects.requireNonNull(encryptor, "encryptor cannot be null");
  }

  public PostgresConnection getConnection(UUID connectionId) {
    return repository
        .findById(connectionId)
        .orElseThrow(() -> new IllegalArgumentException("PostgreSQL connection not found"));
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
        if (!editingValue.isIntegralNumber() || !editingValue.canConvertToInt()) {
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

    updated.setId(old.getId());

    return repository.save(updated);
  }

  public void deleteConnection(UUID connectionId) {

    if (!repository.existsById(connectionId)) {
      throw new IllegalArgumentException("PostgreSQL connection not found");
    }

    repository.deleteById(connectionId);
  }
}
