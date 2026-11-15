package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapters.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataEncryptedMessageRepository extends JpaRepository<EncryptedMessageJpaEntity, UUID> {
    boolean existsByOwnerIdAndEncryptedMessage(UUID ownerId, String encryptedMessage);

    Slice<EncryptedMessageJpaEntity> findByOwnerIdOrderByCreatedAtDescIdDesc(
            UUID ownerId,
            Pageable pageable
    );
}
