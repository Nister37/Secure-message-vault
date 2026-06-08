package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EncryptedMessageRepository
        extends JpaRepository<EncryptedMessageEntity, UUID> {

    boolean existsByOwnerIdAndEncryptedMessage(
            UUID ownerId,
            String encryptedMessage
    );

    List<EncryptedMessageEntity> findByOwnerIdOrderByCreatedAtDescIdDesc(
            UUID ownerId,
            Pageable pageable
    );
}
