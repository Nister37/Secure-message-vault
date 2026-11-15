package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core use case implementation for listing user message history.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DefaultListUserMessagesUseCase implements ListUserMessagesUseCase {

    private static final int HISTORY_PAGE_SIZE = 10;

    private final MessagePersistencePort persistencePort;

    @Override
    public SliceResponse<EncryptedMessage> history(UserId ownerId, int page) {
        return persistencePort.findByOwnerId(
                ownerId,
                page,
                HISTORY_PAGE_SIZE
        );
    }
}
