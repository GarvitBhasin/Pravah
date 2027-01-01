package com.pravah.Security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class EncryptionServiceTest {
  private static final String KEY = Base64.getEncoder().encodeToString(new byte[32]);

  @Test
  void encryptsWithRandomNonceAndDecrypts() {
    EncryptionService service = new EncryptionService(KEY);
    String first = service.encrypt("secret");
    String second = service.encrypt("secret");
    assertThat(first).isNotEqualTo(second);
    assertThat(service.decrypt(first)).isEqualTo("secret");
  }

  @Test
  void rejectsInvalidCiphertextAndKeyConfiguration() {
    EncryptionService service = new EncryptionService(KEY);
    assertThatThrownBy(() -> service.decrypt("bad")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> service.decrypt("v1:YWJj"))
        .isInstanceOf(IllegalArgumentException.class);
    byte[] otherKey = new byte[32];
    otherKey[0] = 1;
    String ciphertext =
        new EncryptionService(Base64.getEncoder().encodeToString(otherKey)).encrypt("secret");
    assertThatThrownBy(() -> service.decrypt(ciphertext)).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> new EncryptionService("bad base64!"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () -> new EncryptionService(Base64.getEncoder().encodeToString(new byte[16])))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
