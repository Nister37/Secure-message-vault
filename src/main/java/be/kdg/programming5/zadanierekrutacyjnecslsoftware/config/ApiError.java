package be.kdg.programming5.zadanierekrutacyjnecslsoftware.config;

import java.net.URI;
import java.util.Map;

/**
 * Standard API error response aligning with RFC 7807 Problem Details
 * while preserving backwards compatibility with code, message, and fieldErrors.
 */
public record ApiError(
        String code,
        String message,
        int status,
        String title,
        String detail,
        URI type,
        Map<String, String> fieldErrors
) {
    private static final URI BLANK_TYPE = URI.create("about:blank");

    public ApiError(String code, String message) {
        this(code, message, 400, code, message, BLANK_TYPE, Map.of());
    }

    public ApiError(String code, String message, Map<String, String> fieldErrors) {
        this(code, message, 400, code, message, BLANK_TYPE, fieldErrors);
    }

    public ApiError(String code, String message, int status, Map<String, String> fieldErrors) {
        this(code, message, status, code, message, BLANK_TYPE, fieldErrors);
    }
}
