package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.DecryptMessageCommand;

/**
 * Inbound port for decrypting an encrypted message owned by an authenticated user.
 */
public interface DecryptMessageUseCase {

    String decrypt(DecryptMessageCommand command);

    default String decrypt(UserId ownerId, String encryptedMessage) {
        return decrypt(new DecryptMessageCommand(ownerId, encryptedMessage));
    }
}
