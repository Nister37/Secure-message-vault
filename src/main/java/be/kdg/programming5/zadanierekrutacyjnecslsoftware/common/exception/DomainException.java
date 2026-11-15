package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Base domain exception providing error code, HTTP status, and optional field errors.
 */
public abstract class DomainException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
    private final Map<String, String> fieldErrors;

    protected DomainException(String errorCode, String message, HttpStatus httpStatus) {
        this(errorCode, message, httpStatus, Map.of(), null);
    }

    protected DomainException(String errorCode, String message, HttpStatus httpStatus, Throwable cause) {
        this(errorCode, message, httpStatus, Map.of(), cause);
    }

    protected DomainException(
            String errorCode,
            String message,
            HttpStatus httpStatus,
            Map<String, String> fieldErrors,
            Throwable cause
    ) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.fieldErrors = fieldErrors != null ? fieldErrors : Map.of();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
