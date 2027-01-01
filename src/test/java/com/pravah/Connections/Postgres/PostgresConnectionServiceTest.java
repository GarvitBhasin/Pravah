package com.pravah.Connections.Postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pravah.Security.EncryptionService;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PostgresConnectionServiceTest {
  private final PostgresConnectionRepository repository = mock(PostgresConnectionRepository.class);
  private final EncryptionService encryption = mock(EncryptionService.class);
  private final PostgresConnectionService service =
      new PostgresConnectionService(repository, encryption);

  @Test
  void encryptsPasswordBeforeSavingAndRetrievesConnection() {
    when(encryption.encrypt("plain")).thenReturn("cipher");
    when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    PostgresConnection result =
        service.createConnection("name", "host", 5432, "db", "user", "plain");
    assertThat(result.getEncryptedPassword()).isEqualTo("cipher");
    verify(repository).save(argThat(c -> c.getEncryptedPassword().equals("cipher")));
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.of(result));
    assertThat(service.getConnection(id)).isSameAs(result);
  }

  @Test
  void editsAndReencryptsPasswordAndRejectsUnknownOrMissingConnection() {
    UUID id = UUID.randomUUID();
    PostgresConnection original =
        new PostgresConnection("old", "db", "host", 5432, "user", "cipher");
    original.setId(id);
    when(repository.findById(id)).thenReturn(Optional.of(original));
    when(encryption.encrypt("new-password")).thenReturn("new-cipher");
    when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    PostgresConnection updated =
        service.editConnection(id, "password", new ObjectMapper().valueToTree("new-password"));
    assertThat(updated.getEncryptedPassword()).isEqualTo("new-cipher");
    assertThat(updated.getId()).isEqualTo(id);
    assertThatThrownBy(() -> service.editConnection(id, "bad", new ObjectMapper().valueToTree("x")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid connection field");
    UUID missing = UUID.randomUUID();
    when(repository.findById(missing)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.getConnection(missing))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void deletesExistingAndRejectsMissingConnection() {
    UUID id = UUID.randomUUID();
    when(repository.existsById(id)).thenReturn(true, false);
    service.deleteConnection(id);
    verify(repository).deleteById(id);
    assertThatThrownBy(() -> service.deleteConnection(id))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
