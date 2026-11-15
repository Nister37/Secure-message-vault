package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core use case implementation for decrypting messages.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DefaultDecryptMessageUseCase implements DecryptMessageUseCase {

    private final CipherEnginePort cipherEngine;
    private final MessagePersistencePort persistencePort;

    @Override
    public String decrypt(DecryptMessageCommand command) {
        if (!persistencePort.existsByOwnerIdAndEncryptedMessage(command.ownerId(), command.encryptedMessage())) {
            throw new MessageCryptoException("Message could not be decrypted");
        }

        return cipherEngine.decrypt(command.encryptedMessage());
    }
}
