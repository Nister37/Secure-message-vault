package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * PostgreSQL JPA entity storing encrypted messages scoped by owning user.
 */
@Entity
@Table(name = "encrypted_messages")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EncryptedMessageJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private UUID ownerId;

    @Column(name = "encrypted_message", nullable = false, updatable = false, columnDefinition = "TEXT")
    private String encryptedMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
