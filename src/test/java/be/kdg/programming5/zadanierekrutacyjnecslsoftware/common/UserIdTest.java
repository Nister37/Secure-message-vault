package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserIdTest {

    @Test
    void createsUserIdFromUuid() {
        UUID uuid = UUID.randomUUID();
        UserId userId = UserId.of(uuid);

        assertThat(userId.value()).isEqualTo(uuid);
        assertThat(userId.toString()).isEqualTo(uuid.toString());
    }

    @Test
    void generatesRandomUserId() {
        UserId userId1 = UserId.random();
        UserId userId2 = UserId.random();

        assertThat(userId1).isNotNull();
        assertThat(userId2).isNotNull();
        assertThat(userId1).isNotEqualTo(userId2);
    }

    @Test
    void createsUserIdFromString() {
        String uuidString = "11111111-1111-1111-1111-111111111111";
        UserId userId = UserId.fromString(uuidString);

        assertThat(userId.value()).isEqualTo(UUID.fromString(uuidString));
    }

    @Test
    void rejectsNullValue() {
        assertThatThrownBy(() -> new UserId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("User id value must not be null");
    }

    @Test
    void verifiesValueObjectEquality() {
        UUID uuid = UUID.randomUUID();
        UserId userId1 = UserId.of(uuid);
        UserId userId2 = UserId.of(uuid);
        UserId userId3 = UserId.random();

        assertThat(userId1).isEqualTo(userId2);
        assertThat(userId1.hashCode()).isEqualTo(userId2.hashCode());
        assertThat(userId1).isNotEqualTo(userId3);
    }
}
