package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out;

/**
 * Outbound port for cryptographic encryption and decryption operations.
 */
public interface CipherEnginePort {
    /**
     * Encrypts plaintext into a transport-safe ciphertext string.
     */
    String encrypt(String plaintext);

    /**
     * Decrypts a ciphertext string into the original plaintext.
     */
    String decrypt(String encryptedMessage);
}
