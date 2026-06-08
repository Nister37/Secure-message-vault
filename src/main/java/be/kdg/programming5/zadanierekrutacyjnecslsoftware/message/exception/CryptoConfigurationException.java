package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception;

public class CryptoConfigurationException extends RuntimeException {
    public CryptoConfigurationException(String message) {
        super(message);
    }
    public CryptoConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
