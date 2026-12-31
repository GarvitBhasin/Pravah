package com.pravah.Connections.Postgres;

import com.pravah.Connections.Postgres.DTO.CreatePostgresConnectionRequest;
import com.pravah.Connections.Postgres.DTO.EditPostgresConnectionRequest;
import com.pravah.Connections.Postgres.DTO.PostgresConnectionResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/connections/postgres")
public class PostgresConnectionController {

  private final PostgresConnectionService service;

  public PostgresConnectionController(PostgresConnectionService service) {
    this.service = service;
  }

  // Create a connection
  @PostMapping
  public ResponseEntity<PostgresConnectionResponse> createConnection(
      @RequestBody CreatePostgresConnectionRequest request) {
    PostgresConnection connection =
        service.createConnection(
            request.connectionName(),
            request.host(),
            request.port(),
            request.databaseName(),
            request.username(),
            request.password());

    return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(connection));
  }

  // Retrieve all saved connections
  @GetMapping
  public ResponseEntity<List<PostgresConnectionResponse>> getConnections() {
    List<PostgresConnection> connections = service.getConnections();

    return ResponseEntity.ok(connections.stream().map(this::toResponse).toList());
  }

  // Edit one connection field
  @PatchMapping("/{id}")
  public ResponseEntity<PostgresConnectionResponse> editConnection(
      @PathVariable UUID id, @RequestBody EditPostgresConnectionRequest request) {
    PostgresConnection updated =
        service.editConnection(id, request.field(), request.editingValue());

    return ResponseEntity.ok(toResponse(updated));
  }

  // Delete a connection
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteConnection(@PathVariable UUID id) {
    service.deleteConnection(id);

    return ResponseEntity.noContent().build();
  }

  private PostgresConnectionResponse toResponse(PostgresConnection connection) {
    return new PostgresConnectionResponse(
        connection.getId(),
        connection.getConnectionName(),
        connection.getDatabaseName(),
        connection.getHost(),
        connection.getPort(),
        connection.getUsername());
  }
}
