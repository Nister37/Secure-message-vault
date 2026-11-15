package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core use case implementation for encrypting messages.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class DefaultEncryptMessageUseCase implements EncryptMessageUseCase {

    private final CipherEnginePort cipherEngine;
    private final MessagePersistencePort persistencePort;

    @Override
    public EncryptedMessage encrypt(EncryptMessageCommand command) {
        return persistencePort.save(new EncryptedMessage(
                command.ownerId(),
                cipherEngine.encrypt(command.plaintext())
        ));
    }
}
