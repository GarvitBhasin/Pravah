package com.pravah.NodeExecutors.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pravah.Connections.Postgres.PostgresConnection;
import com.pravah.Connections.Postgres.PostgresConnectionService;
import com.pravah.Security.EncryptionService;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class PostgresExecutorTest {
  private final ObjectMapper mapper = new ObjectMapper();
  private final PostgresConnectionService connections = mock(PostgresConnectionService.class);
  private final EncryptionService encryption = mock(EncryptionService.class);
  private final PostgresExecutor executor = new PostgresExecutor(connections, encryption, mapper);
  private final UUID connectionId = UUID.randomUUID();

  private Node node(ObjectNode config) {
    return new Node("query", NodeType.POSTGRES, config);
  }

  private ObjectNode config() {
    return mapper
        .createObjectNode()
        .put("query", "select ?")
        .put("connectorId", connectionId.toString())
        .put("maxRows", 20)
        .put("returnAffectedRows", true);
  }

  private PostgresConnection saved() {
    return new PostgresConnection("local", "db", "localhost", 5432, "user", "cipher");
  }

  @Test
  void rejectsInvalidConfigurationBeforeConnecting() {
    assertThatThrownBy(() -> executor.execute(node(mapper.createObjectNode()), mapper.nullNode()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid query");
    ObjectNode badId = config().put("connectorId", "nope");
    assertThatThrownBy(() -> executor.execute(node(badId), mapper.nullNode()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid connector ID");
    ObjectNode badRows = config().put("maxRows", -1);
    assertThatThrownBy(() -> executor.execute(node(badRows), mapper.nullNode()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid maxRows");
    ObjectNode badFlag = config().put("returnAffectedRows", "yes");
    assertThatThrownBy(() -> executor.execute(node(badFlag), mapper.nullNode()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid returnAffectedRows");
    verifyNoInteractions(connections);
  }

  @Test
  void bindsSupportedParametersAndClosesJdbcResources() throws Exception {
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    when(connection.prepareStatement("select ?")).thenReturn(statement);
    when(statement.execute()).thenReturn(false);
    when(statement.getUpdateCount()).thenReturn(3);
    when(connections.getConnection(connectionId)).thenReturn(saved());
    when(encryption.decrypt("cipher")).thenReturn("secret");
    ObjectNode configured = config();
    configured.set("parameters", mapper.readTree("[\"s\",true,7,2.5,null]"));
    try (MockedStatic<java.sql.DriverManager> driver = mockStatic(java.sql.DriverManager.class)) {
      driver
          .when(
              () ->
                  java.sql.DriverManager.getConnection(
                      "jdbc:postgresql://localhost:5432/db", "user", "secret"))
          .thenReturn(connection);
      assertThat(executor.execute(node(configured), mapper.nullNode()).path("rowsAffected").asInt())
          .isEqualTo(3);
    }
    verify(statement).setString(1, "s");
    verify(statement).setBoolean(2, true);
    verify(statement).setLong(3, 7L);
    verify(statement).setBigDecimal(eq(4), any());
    verify(statement).setObject(5, null);
    verify(statement).setMaxRows(20);
    verify(statement).close();
    verify(connection).close();
  }

  @Test
  void returnsRowsForSelectAndReturningQueries() throws Exception {
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    ResultSet result = mock(ResultSet.class);
    ResultSetMetaData metadata = mock(ResultSetMetaData.class);
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.execute()).thenReturn(true);
    when(statement.getResultSet()).thenReturn(result);
    when(result.getMetaData()).thenReturn(metadata);
    when(metadata.getColumnCount()).thenReturn(1);
    when(metadata.getColumnLabel(1)).thenReturn("value");
    when(result.next()).thenReturn(true, false);
    when(result.getObject(1)).thenReturn("ok");
    when(connections.getConnection(connectionId)).thenReturn(saved());
    when(encryption.decrypt("cipher")).thenReturn("secret");
    try (MockedStatic<java.sql.DriverManager> driver = mockStatic(java.sql.DriverManager.class)) {
      driver
          .when(() -> java.sql.DriverManager.getConnection(anyString(), anyString(), anyString()))
          .thenReturn(connection);
      assertThat(
              executor
                  .execute(node(config()), mapper.nullNode())
                  .path("rows")
                  .get(0)
                  .path("value")
                  .asText())
          .isEqualTo("ok");
    }
    verify(result).close();
    verify(statement).close();
    verify(connection).close();
  }
}
