package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;

public final class AesGcmMessageCipher implements MessageCipher {

    private static final int AES_KEY_LENGTH_BYTES = 16;
    private static final int IV_LENGTH_BYTES = 12;
    private static final int AUTHENTICATION_TAG_BYTES = 16;
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int AUTHENTICATION_TAG_BITS = 128;

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Validates the key eagerly so invalid runtime configuration fails before
     * processing application data.
     *
     * @param secretKey AES-128 key; callers remain responsible for secure key
     *                  loading and backup
     * @throws NullPointerException when the key is {@code null}
     * @throws IllegalArgumentException when the key is not a 128-bit AES key
     */
    public AesGcmMessageCipher(SecretKey secretKey) {
        this.secretKey = validateKey(secretKey);
    }

    /**
     * @return Base64 value containing IV, ciphertext, and GCM tag
     * @throws MessageCryptoException when encryption cannot be completed
     */
    @Override
    public String encrypt(String plaintext) {
        Objects.requireNonNull(plaintext, "plaintext must not be null");

        byte[] initializationVector = new byte[IV_LENGTH_BYTES];
        secureRandom.nextBytes(initializationVector);

        try {
            Cipher cipher = initializedCipher(Cipher.ENCRYPT_MODE, initializationVector);
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] encryptedMessage = new byte[initializationVector.length + ciphertext.length];
            System.arraycopy(initializationVector, 0, encryptedMessage, 0, initializationVector.length);
            System.arraycopy(ciphertext, 0, encryptedMessage, initializationVector.length, ciphertext.length);
            return Base64.getEncoder().encodeToString(encryptedMessage);
        } catch (GeneralSecurityException exception) {
            throw new MessageCryptoException("Message encryption failed", exception);
        }
    }

    /**
     * @throws MessageCryptoException when input is malformed, modified, or uses
     *                                a different key
     */
    @Override
    public String decrypt(String encryptedMessage) {
        Objects.requireNonNull(encryptedMessage, "encryptedMessage must not be null");

        try {
            byte[] decodedMessage = Base64.getDecoder().decode(encryptedMessage);
            validateEncryptedMessageLength(decodedMessage);

            byte[] initializationVector = Arrays.copyOfRange(decodedMessage, 0, IV_LENGTH_BYTES);
            byte[] ciphertext = Arrays.copyOfRange(
                    decodedMessage,
                    IV_LENGTH_BYTES,
                    decodedMessage.length
            );

            Cipher cipher = initializedCipher(Cipher.DECRYPT_MODE, initializationVector);
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new MessageCryptoException("Message decryption failed", exception);
        }
    }

    private Cipher initializedCipher(int mode, byte[] initializationVector)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(
                mode,
                secretKey,
                new GCMParameterSpec(AUTHENTICATION_TAG_BITS, initializationVector)
        );
        return cipher;
    }

    private SecretKey validateKey(SecretKey key) {
        Objects.requireNonNull(key, "secretKey must not be null");
        byte[] keyBytes = key.getEncoded();
        if (!"AES".equalsIgnoreCase(key.getAlgorithm())
                || keyBytes == null
                || keyBytes.length != AES_KEY_LENGTH_BYTES) {
            throw new IllegalArgumentException("secretKey must be a 128-bit AES key");
        }
        return key;
    }

    private void validateEncryptedMessageLength(byte[] encryptedMessage) {
        int minimumLength = IV_LENGTH_BYTES + AUTHENTICATION_TAG_BYTES;
        if (encryptedMessage.length < minimumLength) {
            throw new IllegalArgumentException("Encrypted message is too short");
        }
    }
}
