package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto;


public interface MessageCipher {
    String encrypt(String plaintext);
    String decrypt(String encryptedMessage);
}
