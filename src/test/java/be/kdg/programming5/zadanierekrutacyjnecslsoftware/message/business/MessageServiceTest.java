package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence.EncryptedMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageServiceTest {

    private static final UUID OWNER_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    private MessageCipher messageCipher;
    private EncryptedMessageRepository messageRepository;
    private MessageService messageService;

    @BeforeEach
    void setUp() {
        messageCipher = mock(MessageCipher.class);
        messageRepository = mock(EncryptedMessageRepository.class);
        messageService = new MessageService(messageCipher, messageRepository);
    }

    @Test
    void rejectsDecryptWhenMessageIsNotOwnedByCurrentUser() {
        when(messageRepository.existsByOwnerIdAndEncryptedMessage(OWNER_ID, "encrypted"))
                .thenReturn(false);

        assertThatThrownBy(() -> messageService.decrypt(OWNER_ID, "encrypted"))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message could not be decrypted");

        verify(messageCipher, never()).decrypt(any());
    }

    @Test
    void loadsHistoryInPagesOfTen() {
        when(messageRepository.findByOwnerIdOrderByCreatedAtDescIdDesc(
                any(UUID.class),
                any(Pageable.class)
        )).thenReturn(new SliceImpl<>(List.of()));

        messageService.history(OWNER_ID, 2);

        verify(messageRepository).findByOwnerIdOrderByCreatedAtDescIdDesc(
                OWNER_ID,
                PageRequest.of(2, 10)
        );
    }
}
