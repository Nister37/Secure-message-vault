package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultDecryptMessageUseCaseTest {

    private static final UserId OWNER_ID = TestHelper.DEFAULT_USER_ID;

    private CipherEnginePort cipherEngine;
    private MessagePersistencePort persistencePort;
    private DefaultDecryptMessageUseCase useCase;

    @BeforeEach
    void setUp() {
        cipherEngine = mock(CipherEnginePort.class);
        persistencePort = mock(MessagePersistencePort.class);
        useCase = new DefaultDecryptMessageUseCase(cipherEngine, persistencePort);
    }

    @Test
    void decryptsOwnedMessageSuccessfully() {
        when(persistencePort.existsByOwnerIdAndEncryptedMessage(OWNER_ID, "cipher-payload"))
                .thenReturn(true);
        when(cipherEngine.decrypt("cipher-payload")).thenReturn("plain secret");

        String plaintext = useCase.decrypt(new DecryptMessageCommand(OWNER_ID, "cipher-payload"));

        assertThat(plaintext).isEqualTo("plain secret");
        verify(cipherEngine).decrypt("cipher-payload");
    }

    @Test
    void rejectsDecryptionWhenMessageNotOwnedByCallingUser() {
        when(persistencePort.existsByOwnerIdAndEncryptedMessage(OWNER_ID, "foreign-cipher"))
                .thenReturn(false);

        assertThatThrownBy(() -> useCase.decrypt(new DecryptMessageCommand(OWNER_ID, "foreign-cipher")))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message could not be decrypted");

        verify(cipherEngine, never()).decrypt("foreign-cipher");
    }
}
