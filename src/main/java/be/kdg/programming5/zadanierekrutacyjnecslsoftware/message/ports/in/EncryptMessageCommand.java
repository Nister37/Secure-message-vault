package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;

import java.util.Objects;

/**
 * Inbound command model for encrypting a message.
 */
public record EncryptMessageCommand(
        UserId ownerId,
        String plaintext
) {
    public EncryptMessageCommand {
        Objects.requireNonNull(ownerId, "ownerId must not be null");
        Objects.requireNonNull(plaintext, "plaintext must not be null");
    }
}
