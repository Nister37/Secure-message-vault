package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.EncryptMessageCommand;

/**
 * Inbound port for encrypting and persisting a message for an authenticated user.
 */
public interface EncryptMessageUseCase {

    EncryptedMessage encrypt(EncryptMessageCommand command);

    default EncryptedMessage encrypt(UserId ownerId, String plaintext) {
        return encrypt(new EncryptMessageCommand(ownerId, plaintext));
    }
}
