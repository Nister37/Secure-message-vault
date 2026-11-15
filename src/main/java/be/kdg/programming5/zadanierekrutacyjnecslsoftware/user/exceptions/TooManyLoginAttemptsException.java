package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.exceptions;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class TooManyLoginAttemptsException extends DomainException {
    public TooManyLoginAttemptsException() {
        super(
                "TOO_MANY_LOGIN_ATTEMPTS",
                "Too many failed login attempts. Please wait 1 minute before trying again.",
                HttpStatus.TOO_MANY_REQUESTS
        );
    }
}
