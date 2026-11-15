package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;

import java.util.Objects;

/**
 * Inbound command model for decrypting an encrypted message.
 */
public record DecryptMessageCommand(
        UserId ownerId,
        String encryptedMessage
) {
    public DecryptMessageCommand {
        Objects.requireNonNull(ownerId, "ownerId must not be null");
        Objects.requireNonNull(encryptedMessage, "encryptedMessage must not be null");
    }
}
