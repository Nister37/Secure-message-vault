package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto;

/**
 * Boundary for reversible message encryption.
 *
 * <p>The application depends on this contract rather than directly on
 * AES-GCM, which keeps the service focused on message ownership and storage
 * while the implementation owns key and ciphertext details.</p>
 */
public interface MessageCipher {
    /**
     * Encrypts plaintext into the transport-safe format stored by the app.
     */
    String encrypt(String plaintext);

    /**
     * Decrypts a value produced by {@link #encrypt(String)}.
     */
    String decrypt(String encryptedMessage);
}
