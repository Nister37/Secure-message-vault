package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncryptedMessageTest {

    private static final UserId OWNER_ID = TestHelper.DEFAULT_USER_ID;

    @Test
    void constructsEncryptedMessageWithGeneratedIdAndTimestamp() {
        EncryptedMessage message = new EncryptedMessage(OWNER_ID, "secret-ciphertext");

        assertThat(message.getId()).isNotNull();
        assertThat(message.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(message.getEncryptedMessage()).isEqualTo("secret-ciphertext");
        assertThat(message.getCreatedAt()).isNotNull();
    }

    @Test
    void constructsEncryptedMessageWithExplicitFields() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        EncryptedMessage message = new EncryptedMessage(id, OWNER_ID, "cipher", now);

        assertThat(message.getId()).isEqualTo(id);
        assertThat(message.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(message.getEncryptedMessage()).isEqualTo("cipher");
        assertThat(message.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void rejectsNullFieldsInConstructor() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        assertThatThrownBy(() -> new EncryptedMessage(null, OWNER_ID, "cipher", now))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("id must not be null");

        assertThatThrownBy(() -> new EncryptedMessage(id, null, "cipher", now))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ownerId must not be null");

        assertThatThrownBy(() -> new EncryptedMessage(id, OWNER_ID, null, now))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("encryptedMessage must not be null");

        assertThatThrownBy(() -> new EncryptedMessage(id, OWNER_ID, "cipher", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("createdAt must not be null");
    }

    @Test
    void basesEqualityAndHashCodeSolelyOnId() {
        UUID sharedId = UUID.randomUUID();
        Instant t1 = Instant.now();
        Instant t2 = t1.plusSeconds(60);

        EncryptedMessage msg1 = new EncryptedMessage(sharedId, OWNER_ID, "cipher1", t1);
        EncryptedMessage msg2 = new EncryptedMessage(sharedId, UserId.random(), "cipher2", t2);
        EncryptedMessage msg3 = new EncryptedMessage(UUID.randomUUID(), OWNER_ID, "cipher1", t1);

        assertThat(msg1).isEqualTo(msg2);
        assertThat(msg1.hashCode()).isEqualTo(msg2.hashCode());

        assertThat(msg1).isNotEqualTo(msg3);
        assertThat(msg1).isNotEqualTo(null);
        assertThat(msg1).isNotEqualTo("other object");
    }
}
