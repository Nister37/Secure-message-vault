package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.CipherEnginePort;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.MessagePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageServiceTest {

    private static final UserId OWNER_ID =
            UserId.fromString("11111111-1111-1111-1111-111111111111");

    private CipherEnginePort cipherEngine;
    private MessagePersistencePort persistencePort;
    private MessageService messageService;

    @BeforeEach
    void setUp() {
        cipherEngine = mock(CipherEnginePort.class);
        persistencePort = mock(MessagePersistencePort.class);
        messageService = new MessageService(cipherEngine, persistencePort);
    }

    @Test
    void encryptsAndSavesMessage() {
        when(cipherEngine.encrypt("plain text")).thenReturn("ciphertext");
        when(persistencePort.save(any(EncryptedMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EncryptedMessage result = messageService.encrypt(OWNER_ID, "plain text");

        assertThat(result.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(result.getEncryptedMessage()).isEqualTo("ciphertext");
        verify(cipherEngine).encrypt("plain text");
        verify(persistencePort).save(any(EncryptedMessage.class));
    }

    @Test
    void decryptsOwnedMessage() {
        when(persistencePort.existsByOwnerIdAndEncryptedMessage(OWNER_ID, "encrypted"))
                .thenReturn(true);
        when(cipherEngine.decrypt("encrypted")).thenReturn("plain text");

        String result = messageService.decrypt(OWNER_ID, "encrypted");

        assertThat(result).isEqualTo("plain text");
        verify(cipherEngine).decrypt("encrypted");
    }

    @Test
    void rejectsDecryptWhenMessageIsNotOwnedByCurrentUser() {
        when(persistencePort.existsByOwnerIdAndEncryptedMessage(OWNER_ID, "encrypted"))
                .thenReturn(false);

        assertThatThrownBy(() -> messageService.decrypt(OWNER_ID, "encrypted"))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message could not be decrypted");

        verify(cipherEngine, never()).decrypt(any());
    }

    @Test
    void loadsHistoryInPagesOfTen() {
        when(persistencePort.findByOwnerId(
                eq(OWNER_ID),
                eq(2),
                eq(10)
        )).thenReturn(new SliceResponse<>(List.of(), false));

        SliceResponse<EncryptedMessage> result = messageService.history(OWNER_ID, 2);

        assertThat(result).isNotNull();
        assertThat(result.content()).isEmpty();
        assertThat(result.hasNext()).isFalse();
        verify(persistencePort).findByOwnerId(
                OWNER_ID,
                2,
                10
        );
    }
}
