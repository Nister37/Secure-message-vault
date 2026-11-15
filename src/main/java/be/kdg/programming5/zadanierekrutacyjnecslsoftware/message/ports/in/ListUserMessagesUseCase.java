package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;

/**
 * Inbound port for listing encrypted message history for an authenticated user.
 */
public interface ListUserMessagesUseCase {
    SliceResponse<EncryptedMessage> history(UserId ownerId, int page);
}
