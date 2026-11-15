package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Strongly typed value object representing user identity to eliminate primitive obsession.
 */
public record UserId(UUID value) implements Serializable {
    public UserId {
        Objects.requireNonNull(value, "User id value must not be null");
    }

    public static UserId of(UUID value) {
        return new UserId(value);
    }

    public static UserId random() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId fromString(String id) {
        return new UserId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
