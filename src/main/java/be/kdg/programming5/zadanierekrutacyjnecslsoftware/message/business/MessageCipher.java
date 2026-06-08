package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;


public interface MessageCipher {

    String encrypt(String plaintext);

    String decrypt(String encryptedMessage);
}
