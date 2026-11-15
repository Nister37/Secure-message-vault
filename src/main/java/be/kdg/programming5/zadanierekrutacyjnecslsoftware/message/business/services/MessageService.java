package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.MessagePersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Message application service implementing domain use case ports.
 */
@Service
@RequiredArgsConstructor
public class MessageService implements EncryptMessageUseCase, DecryptMessageUseCase, ListUserMessagesUseCase {
    private static final int HISTORY_PAGE_SIZE = 10;

    private final CipherEnginePort cipherEngine;
    private final MessagePersistencePort persistencePort;

    @Override
    @Transactional
    public EncryptedMessage encrypt(EncryptMessageCommand command) {
        return persistencePort.save(new EncryptedMessage(
                command.ownerId(),
                cipherEngine.encrypt(command.plaintext())
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public String decrypt(DecryptMessageCommand command) {
        if (!persistencePort.existsByOwnerIdAndEncryptedMessage(command.ownerId(), command.encryptedMessage())) {
            throw new MessageCryptoException("Message could not be decrypted");
        }

        return cipherEngine.decrypt(command.encryptedMessage());
    }

    @Override
    @Transactional(readOnly = true)
    public SliceResponse<EncryptedMessage> history(UserId ownerId, int page) {
        return persistencePort.findByOwnerId(
                ownerId,
                page,
                HISTORY_PAGE_SIZE
        );
    }
}
