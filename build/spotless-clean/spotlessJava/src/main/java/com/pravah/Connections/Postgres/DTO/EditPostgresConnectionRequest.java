package com.pravah.Connections.Postgres.DTO;

import com.fasterxml.jackson.databind.JsonNode;

public record EditPostgresConnectionRequest(String field, JsonNode editingValue) {}
