package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DecryptMessageRequest(
        @NotBlank(message = "Encrypted message is required")
        @Size(
                max = MAX_ENCRYPTED_MESSAGE_CHARACTERS,
                message = "Encrypted message must not exceed 54000 characters"
        )
        String message
) {
    public static final int MAX_ENCRYPTED_MESSAGE_CHARACTERS = 54_000;
}
