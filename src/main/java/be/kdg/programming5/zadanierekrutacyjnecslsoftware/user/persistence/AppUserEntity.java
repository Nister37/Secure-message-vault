package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUserEntity {
    @Id
    @Getter
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    @Getter
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    @Getter
    private String passwordHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

}
