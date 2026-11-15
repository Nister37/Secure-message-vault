package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionTest {

    private static class ConcreteDomainException extends DomainException {
        ConcreteDomainException(String code, String message, HttpStatus status) {
            super(code, message, status);
        }

        ConcreteDomainException(String code, String message, HttpStatus status, Throwable cause) {
            super(code, message, status, cause);
        }

        ConcreteDomainException(String code, String message, HttpStatus status, Map<String, String> fieldErrors, Throwable cause) {
            super(code, message, status, fieldErrors, cause);
        }
    }

    @Test
    void capturesBasicExceptionDetails() {
        ConcreteDomainException exception = new ConcreteDomainException("TEST_ERROR", "Something broke", HttpStatus.BAD_REQUEST);

        assertThat(exception.getErrorCode()).isEqualTo("TEST_ERROR");
        assertThat(exception.getMessage()).isEqualTo("Something broke");
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getFieldErrors()).isEmpty();
        assertThat(exception.getCause()).isNull();
    }

    @Test
    void capturesCauseAndFieldErrors() {
        RuntimeException cause = new RuntimeException("root cause");
        Map<String, String> errors = Map.of("field", "must not be blank");
        ConcreteDomainException exception = new ConcreteDomainException("VALIDATION_ERROR", "Validation failed", HttpStatus.UNPROCESSABLE_CONTENT, errors, cause);

        assertThat(exception.getErrorCode()).isEqualTo("VALIDATION_ERROR");
        assertThat(exception.getMessage()).isEqualTo("Validation failed");
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(exception.getFieldErrors()).isEqualTo(errors);
        assertThat(exception.getCause()).isSameAs(cause);
    }

    @Test
    void handlesNullFieldErrorsSafely() {
        ConcreteDomainException exception = new ConcreteDomainException("ERR", "msg", HttpStatus.INTERNAL_SERVER_ERROR, null, null);

        assertThat(exception.getFieldErrors()).isNotNull();
        assertThat(exception.getFieldErrors()).isEmpty();
    }
}
