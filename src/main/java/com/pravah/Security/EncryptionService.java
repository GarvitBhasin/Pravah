package com.pravah.Connections.Security;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public final class EncryptionService {

  private static final String ALGORITHM = "AES/GCM/NoPadding";
  private static final String VERSION = "v1:";
  private static final int NONCE_LENGTH = 12;
  private static final int TAG_LENGTH = 128;

  private final SecretKeySpec secretKey;
  private final SecureRandom secureRandom = new SecureRandom();

  public EncryptionService(@Value("${pravah.security.encryption-key}") String encodedKey) {
    byte[] key = Base64.getDecoder().decode(encodedKey);

    if (key.length != 32) {
      throw new IllegalArgumentException("Encryption key must be exactly 32 bytes (256 bits)");
    }

    this.secretKey = new SecretKeySpec(key, "AES");
  }

  public String encrypt(String plaintext) {
    if (plaintext == null) {
      throw new IllegalArgumentException("Plaintext cannot be null");
    }

    try {
      // Generate a unique random nonce for this encryption
      byte[] nonce = new byte[NONCE_LENGTH];
      secureRandom.nextBytes(nonce);

      // Initialize AES-GCM encryption
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, nonce));

      // Encrypt the password
      byte[] encrypted =
          cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));

      // Combine nonce and encrypted data
      byte[] combined = new byte[nonce.length + encrypted.length];

      System.arraycopy(nonce, 0, combined, 0, nonce.length);
      System.arraycopy(encrypted, 0, combined, nonce.length, encrypted.length);

      return VERSION + Base64.getEncoder().encodeToString(combined);

    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("Failed to encrypt secret", e);
    }
  }

  public String decrypt(String ciphertext) {
    if (ciphertext == null || !ciphertext.startsWith(VERSION)) {
      throw new IllegalArgumentException("Invalid encrypted secret");
    }

    try {
      // Decode the stored encrypted data
      byte[] combined = Base64.getDecoder().decode(ciphertext.substring(VERSION.length()));

      if (combined.length <= NONCE_LENGTH) {
        throw new IllegalArgumentException("Invalid encrypted secret");
      }

      // Extract nonce and encrypted data
      byte[] nonce = Arrays.copyOfRange(combined, 0, NONCE_LENGTH);

      byte[] encrypted = Arrays.copyOfRange(combined, NONCE_LENGTH, combined.length);

      // Initialize AES-GCM decryption
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, nonce));

      // Decrypt and verify authenticity
      byte[] plaintext = cipher.doFinal(encrypted);

      return new String(plaintext, java.nio.charset.StandardCharsets.UTF_8);

    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(
          "Failed to decrypt secret. Data may be corrupted or the key may be incorrect.", e);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid encrypted secret", e);
    }
  }
}
