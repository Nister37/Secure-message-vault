package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;

public interface MessageCipher {

    /**
     * @param plaintext UTF-8 string to protect
     * @return Base64-encoded encrypted string
     * @throws MessageCryptoException when encryption fails
     */
    String encrypt(String plaintext);

    /**
     * @param encryptedMessage Base64-encoded encrypted string
     * @return Decrypted UTF-8 string
     * @throws MessageCryptoException when decryption fails
     */
    String decrypt(String encryptedMessage);
}
