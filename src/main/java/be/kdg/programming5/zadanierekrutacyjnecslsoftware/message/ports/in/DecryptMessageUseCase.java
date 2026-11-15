package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;

/**
 * Inbound port for decrypting an encrypted message owned by an authenticated user.
 */
public interface DecryptMessageUseCase {

    String decrypt(DecryptMessageCommand command);

    default String decrypt(UserId ownerId, String encryptedMessage) {
        return decrypt(new DecryptMessageCommand(ownerId, encryptedMessage));
    }
}
