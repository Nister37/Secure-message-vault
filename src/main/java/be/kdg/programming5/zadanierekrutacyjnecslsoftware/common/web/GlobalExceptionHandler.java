package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.web;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        return ResponseEntity.badRequest().body(new ApiError(
                "VALIDATION_FAILED",
                "Request validation failed",
                fieldErrors
        ));
    }

    @ExceptionHandler(InvalidEncryptedMessageException.class)
    ResponseEntity<ApiError> handleCryptoFailure() {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(new ApiError(
                        "DECRYPTION_FAILED",
                        "Message could not be decrypted"
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> handleMalformedRequest() {
        return ResponseEntity.badRequest()
                .body(new ApiError(
                        "MALFORMED_REQUEST",
                        "Request body is malformed"
                ));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiError> handleBadCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                        "INVALID_CREDENTIALS",
                        "Username or password is invalid"
                ));
    }
}
