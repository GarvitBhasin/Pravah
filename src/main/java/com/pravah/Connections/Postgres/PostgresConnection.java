package com.pravah.Connections.Postgres;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "postgres_connections")
public class PostgresConnection {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private String connectionName;
  private String databaseName;
  private String host;
  private int port;
  private String username;
  private String encryptedPassword;

  protected PostgresConnection() {}

  public PostgresConnection(
      String connectionName,
      String databaseName,
      String host,
      int port,
      String username,
      String encryptedPassword) {
    this.connectionName = connectionName;
    this.databaseName = databaseName;
    this.host = host;
    this.port = port;
    this.username = username;
    this.encryptedPassword = encryptedPassword;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getConnectionName() {
    return connectionName;
  }

  public String getDatabaseName() {
    return databaseName;
  }

  public String getHost() {
    return host;
  }

  public int getPort() {
    return port;
  }

  public String getUsername() {
    return username;
  }

  public String getEncryptedPassword() {
    return encryptedPassword;
  }
}
