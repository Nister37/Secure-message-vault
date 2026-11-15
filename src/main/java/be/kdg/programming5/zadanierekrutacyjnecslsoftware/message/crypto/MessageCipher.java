package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto;

/**
 * Boundary for reversible message encryption.
 */
public interface MessageCipher {
    String encrypt(String plaintext);
    String decrypt(String encryptedMessage);
}
