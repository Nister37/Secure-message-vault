package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;

/**
 * Outbound port for persistent storage and retrieval of encrypted messages.
 */
public interface MessagePersistencePort {
    EncryptedMessage save(EncryptedMessage message);
    boolean existsByOwnerIdAndEncryptedMessage(UserId ownerId, String encryptedMessage);
    SliceResponse<EncryptedMessage> findByOwnerId(UserId ownerId, int page, int size);
}
