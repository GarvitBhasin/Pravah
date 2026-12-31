package com.pravah.Connections.Postgres.DTO;

import java.util.UUID;

public record PostgresConnectionResponse(
    UUID id, String connectionName, String databaseName, String host, int port, String username) {}
