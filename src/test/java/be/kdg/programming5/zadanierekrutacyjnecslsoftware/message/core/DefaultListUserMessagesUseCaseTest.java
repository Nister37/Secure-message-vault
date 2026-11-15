package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.core;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.out.MessagePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultListUserMessagesUseCaseTest {

    private static final UserId OWNER_ID = TestHelper.DEFAULT_USER_ID;

    private MessagePersistencePort persistencePort;
    private DefaultListUserMessagesUseCase useCase;

    @BeforeEach
    void setUp() {
        persistencePort = mock(MessagePersistencePort.class);
        useCase = new DefaultListUserMessagesUseCase(persistencePort);
    }

    @Test
    void queriesPersistencePortForUserMessagesWithPageSizeTen() {
        SliceResponse<EncryptedMessage> expectedSlice = new SliceResponse<>(
                List.of(TestHelper.encryptedMessage(OWNER_ID, "cipher1")),
                false
        );
        when(persistencePort.findByOwnerId(OWNER_ID, 1, 10)).thenReturn(expectedSlice);

        SliceResponse<EncryptedMessage> result = useCase.history(OWNER_ID, 1);

        assertThat(result.content()).hasSize(1);
        assertThat(result.hasNext()).isFalse();
        verify(persistencePort).findByOwnerId(OWNER_ID, 1, 10);
    }
}
