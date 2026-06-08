package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception;

public class MessageCryptoException extends RuntimeException {
    public MessageCryptoException(String message) {
        super(message);
    }

    public MessageCryptoException(String message, Throwable cause) {
        super(message, cause);
    }
}
