package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.persistence;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostgresMessagePersistenceAdapterTest {

    private EncryptedMessageRepository repository;
    private PostgresMessagePersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        repository = mock(EncryptedMessageRepository.class);
        adapter = new PostgresMessagePersistenceAdapter(repository);
    }

    @Test
    void savesDomainMessageAndReturnsPersistedAggregate() {
        UserId ownerId = TestHelper.DEFAULT_USER_ID;
        UUID messageId = UUID.randomUUID();
        Instant now = Instant.now();
        EncryptedMessage domainMessage = new EncryptedMessage(messageId, ownerId, "ciphertext_payload", now);

        when(repository.save(any(EncryptedMessageJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EncryptedMessage saved = adapter.save(domainMessage);

        assertThat(saved.getId()).isEqualTo(messageId);
        assertThat(saved.getOwnerId()).isEqualTo(ownerId);
        assertThat(saved.getEncryptedMessage()).isEqualTo("ciphertext_payload");
        assertThat(saved.getCreatedAt()).isEqualTo(now);

        ArgumentCaptor<EncryptedMessageJpaEntity> captor = ArgumentCaptor.forClass(EncryptedMessageJpaEntity.class);
        verify(repository).save(captor.capture());
        EncryptedMessageJpaEntity captured = captor.getValue();
        assertThat(captured.getId()).isEqualTo(messageId);
        assertThat(captured.getOwnerId()).isEqualTo(ownerId.value());
        assertThat(captured.getEncryptedMessage()).isEqualTo("ciphertext_payload");
        assertThat(captured.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void delegatesExistsCheckToRepositoryWithUnwrappedOwnerId() {
        UserId ownerId = TestHelper.DEFAULT_USER_ID;
        when(repository.existsByOwnerIdAndEncryptedMessage(ownerId.value(), "ciphertext")).thenReturn(true);

        boolean exists = adapter.existsByOwnerIdAndEncryptedMessage(ownerId, "ciphertext");

        assertThat(exists).isTrue();
        verify(repository).existsByOwnerIdAndEncryptedMessage(ownerId.value(), "ciphertext");
    }

    @Test
    void queriesSliceAndMapsEntitiesToDomainAggregates() {
        UserId ownerId = TestHelper.DEFAULT_USER_ID;
        UUID id1 = UUID.randomUUID();
        Instant time1 = Instant.now();
        EncryptedMessageJpaEntity entity1 = new EncryptedMessageJpaEntity(id1, ownerId.value(), "cipher1", time1);

        Slice<EncryptedMessageJpaEntity> slice = new SliceImpl<>(List.of(entity1), PageRequest.of(1, 10), true);
        when(repository.findByOwnerIdOrderByCreatedAtDescIdDesc(eq(ownerId.value()), eq(PageRequest.of(1, 10))))
                .thenReturn(slice);

        SliceResponse<EncryptedMessage> response = adapter.findByOwnerId(ownerId, 1, 10);

        assertThat(response.hasNext()).isTrue();
        assertThat(response.content()).hasSize(1);
        EncryptedMessage mapped = response.content().getFirst();
        assertThat(mapped.getId()).isEqualTo(id1);
        assertThat(mapped.getOwnerId()).isEqualTo(ownerId);
        assertThat(mapped.getEncryptedMessage()).isEqualTo("cipher1");
        assertThat(mapped.getCreatedAt()).isEqualTo(time1);
        verify(repository).findByOwnerIdOrderByCreatedAtDescIdDesc(ownerId.value(), PageRequest.of(1, 10));
    }
}
