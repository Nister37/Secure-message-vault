package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.exception.DomainException;
import org.springframework.http.HttpStatus;

/**
 * Domain exception thrown when cryptographic operations fail or ciphertext cannot be decrypted.
 */
public class MessageCryptoException extends DomainException {
    public MessageCryptoException(String message) {
        super("CRYPTO_ERROR", message, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    public MessageCryptoException(String message, Throwable cause) {
        super("CRYPTO_ERROR", message, HttpStatus.UNPROCESSABLE_CONTENT, cause);
    }
}
