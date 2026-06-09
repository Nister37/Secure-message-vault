package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.domain.EncryptedMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EncryptedMessageRepository extends JpaRepository<EncryptedMessage, UUID> {
    boolean existsByOwnerIdAndEncryptedMessage(UUID ownerId, String encryptedMessage);
    List<EncryptedMessage> findByOwnerIdOrderByCreatedAtDescIdDesc(UUID ownerId, Pageable pageable);
}
