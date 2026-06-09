package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Stored encrypted message owned by one authenticated user.
 *
 * <p>This class is both the small domain object used by the message use cases
 * and the JPA mapping for the {@code encrypted_messages} table. Keeping those
 * roles together is intentional here because the model has no behavior that
 * would justify a separate persistence copy.</p>
 */
@Entity
@Table(name = "encrypted_messages")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EncryptedMessage {
    @Id
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "encrypted_message", nullable = false, length = 54_000)
    private String encryptedMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public EncryptedMessage(UUID ownerId, String encryptedMessage) {
        this.id = UUID.randomUUID();
        this.ownerId = ownerId;
        this.encryptedMessage = encryptedMessage;
        this.createdAt = Instant.now();
    }
}
