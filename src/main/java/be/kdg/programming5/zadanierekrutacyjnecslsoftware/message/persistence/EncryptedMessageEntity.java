package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "encrypted_messages")
public class EncryptedMessageEntity {
    @Id
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "encrypted_message", nullable = false, length = 54_000)
    private String encryptedMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EncryptedMessageEntity() {
    }

    public EncryptedMessageEntity(UUID ownerId, String encryptedMessage) {
        this.id = UUID.randomUUID();
        this.ownerId = ownerId;
        this.encryptedMessage = encryptedMessage;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getEncryptedMessage() {
        return encryptedMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
