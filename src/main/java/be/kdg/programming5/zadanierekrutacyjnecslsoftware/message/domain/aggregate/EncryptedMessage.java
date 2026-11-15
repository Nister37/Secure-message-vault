package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Pure domain model representing an encrypted message aggregate owned by an authenticated user.
 * Isolated from JPA annotations and framework dependencies.
 */
public class EncryptedMessage {
    private final UUID id;
    private final UserId ownerId;
    private final String encryptedMessage;
    private final Instant createdAt;

    public EncryptedMessage(UUID id, UserId ownerId, String encryptedMessage, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.encryptedMessage = Objects.requireNonNull(encryptedMessage, "encryptedMessage must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public EncryptedMessage(UserId ownerId, String encryptedMessage) {
        this(UUID.randomUUID(), ownerId, encryptedMessage, Instant.now());
    }

    public UUID getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public String getEncryptedMessage() {
        return encryptedMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EncryptedMessage that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
