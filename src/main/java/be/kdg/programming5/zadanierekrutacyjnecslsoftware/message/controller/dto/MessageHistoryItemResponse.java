package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.StoredMessage;

import java.time.Instant;
import java.util.UUID;

public record MessageHistoryItemResponse(UUID id, String message, Instant createdAt) {
    public static MessageHistoryItemResponse from(StoredMessage message) {
        return new MessageHistoryItemResponse(
                message.id(),
                message.message(),
                message.createdAt()
        );
    }
}
