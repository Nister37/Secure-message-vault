package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidEncryptedMessageException extends DomainException {
    public InvalidEncryptedMessageException(Throwable cause) {
        super(
                "DECRYPTION_FAILED",
                "Message could not be decrypted",
                HttpStatus.UNPROCESSABLE_CONTENT,
                cause
        );
    }

    public InvalidEncryptedMessageException(String message) {
        super(
                "DECRYPTION_FAILED",
                message,
                HttpStatus.UNPROCESSABLE_CONTENT
        );
    }
}
