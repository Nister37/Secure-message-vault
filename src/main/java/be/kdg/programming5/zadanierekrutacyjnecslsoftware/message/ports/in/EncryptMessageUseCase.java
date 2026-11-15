package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;

/**
 * Inbound port for encrypting and persisting a message for an authenticated user.
 */
public interface EncryptMessageUseCase {

    EncryptedMessage encrypt(EncryptMessageCommand command);

    default EncryptedMessage encrypt(UserId ownerId, String plaintext) {
        return encrypt(new EncryptMessageCommand(ownerId, plaintext));
    }
}
