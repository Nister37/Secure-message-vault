package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultEncryptMessageUseCaseTest {

    private static final UserId OWNER_ID = TestHelper.DEFAULT_USER_ID;

    private CipherEnginePort cipherEngine;
    private MessagePersistencePort persistencePort;
    private DefaultEncryptMessageUseCase useCase;

    @BeforeEach
    void setUp() {
        cipherEngine = mock(CipherEnginePort.class);
        persistencePort = mock(MessagePersistencePort.class);
        useCase = new DefaultEncryptMessageUseCase(cipherEngine, persistencePort);
    }

    @Test
    void encryptsAndSavesMessageViaCommand() {
        when(cipherEngine.encrypt("hello world")).thenReturn("ciphertext123");
        when(persistencePort.save(any(EncryptedMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EncryptedMessage saved = useCase.encrypt(new EncryptMessageCommand(OWNER_ID, "hello world"));

        assertThat(saved.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(saved.getEncryptedMessage()).isEqualTo("ciphertext123");
        verify(cipherEngine).encrypt("hello world");
        verify(persistencePort).save(any(EncryptedMessage.class));
    }
}
