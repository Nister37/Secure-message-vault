package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.usecase.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;

/**
 * Composite application service delegating to dedicated use-case services.
 */
public class MessageService implements EncryptMessageUseCase, DecryptMessageUseCase, ListUserMessagesUseCase {

    private final EncryptMessageUseCase encryptMessageUseCase;
    private final DecryptMessageUseCase decryptMessageUseCase;
    private final ListUserMessagesUseCase listUserMessagesUseCase;

    public MessageService(CipherEnginePort cipherEngine, MessagePersistencePort persistencePort) {
        this(
                new DefaultEncryptMessageUseCase(cipherEngine, persistencePort),
                new DefaultDecryptMessageUseCase(cipherEngine, persistencePort),
                new DefaultListUserMessagesUseCase(persistencePort)
        );
    }

    public MessageService(
            EncryptMessageUseCase encryptMessageUseCase,
            DecryptMessageUseCase decryptMessageUseCase,
            ListUserMessagesUseCase listUserMessagesUseCase
    ) {
        this.encryptMessageUseCase = encryptMessageUseCase;
        this.decryptMessageUseCase = decryptMessageUseCase;
        this.listUserMessagesUseCase = listUserMessagesUseCase;
    }

    @Override
    public EncryptedMessage encrypt(EncryptMessageCommand command) {
        return encryptMessageUseCase.encrypt(command);
    }

    @Override
    public String decrypt(DecryptMessageCommand command) {
        return decryptMessageUseCase.decrypt(command);
    }

    @Override
    public SliceResponse<EncryptedMessage> history(UserId ownerId, int page) {
        return listUserMessagesUseCase.history(ownerId, page);
    }
}
