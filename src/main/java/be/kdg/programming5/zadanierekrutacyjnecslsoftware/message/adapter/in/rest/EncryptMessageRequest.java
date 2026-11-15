package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EncryptMessageRequest(
        @NotBlank(message = "Message is required")
        @Size(max = MAX_MESSAGE_CHARACTERS, message = "Message must not exceed 10000 characters")
        String message
) {
    public static final int MAX_MESSAGE_CHARACTERS = 10_000;
}
