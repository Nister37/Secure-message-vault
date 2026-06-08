package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;

import java.time.Instant;
import java.util.UUID;

public record StoredMessage(UUID id, String message, Instant createdAt) {
}
