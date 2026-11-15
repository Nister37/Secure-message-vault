package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.persistence;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Outbound persistence adapter implementing {@link MessagePersistencePort} via Spring Data JPA and PostgreSQL.
 */
@Component
@RequiredArgsConstructor
public class PostgresMessagePersistenceAdapter implements MessagePersistencePort {

    private final EncryptedMessageRepository repository;

    @Override
    public EncryptedMessage save(EncryptedMessage domainMessage) {
        EncryptedMessageJpaEntity entity = new EncryptedMessageJpaEntity(
                domainMessage.getId(),
                domainMessage.getOwnerId().value(),
                domainMessage.getEncryptedMessage(),
                domainMessage.getCreatedAt()
        );
        EncryptedMessageJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsByOwnerIdAndEncryptedMessage(UserId ownerId, String encryptedMessage) {
        return repository.existsByOwnerIdAndEncryptedMessage(ownerId.value(), encryptedMessage);
    }

    @Override
    public SliceResponse<EncryptedMessage> findByOwnerId(UserId ownerId, int page, int size) {
        Slice<EncryptedMessageJpaEntity> slice = repository.findByOwnerIdOrderByCreatedAtDescIdDesc(
                ownerId.value(),
                PageRequest.of(page, size)
        );
        List<EncryptedMessage> content = slice.getContent().stream()
                .map(this::toDomain)
                .toList();
        return new SliceResponse<>(content, slice.hasNext());
    }

    private EncryptedMessage toDomain(EncryptedMessageJpaEntity entity) {
        return new EncryptedMessage(
                entity.getId(),
                UserId.of(entity.getOwnerId()),
                entity.getEncryptedMessage(),
                entity.getCreatedAt()
        );
    }
}
