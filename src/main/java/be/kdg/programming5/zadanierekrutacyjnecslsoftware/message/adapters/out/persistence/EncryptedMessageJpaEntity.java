package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity representing the encrypted_messages table.
 */
@Entity
@Table(name = "encrypted_messages")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EncryptedMessageJpaEntity {
    @Id
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "encrypted_message", nullable = false, length = 54_000)
    private String encryptedMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
