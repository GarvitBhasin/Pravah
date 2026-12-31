package com.pravah.Connections.Postgres.DTO;

public record CreatePostgresConnectionRequest(
    String connectionName,
    String databaseName,
    String host,
    int port,
    String username,
    String password) {}
