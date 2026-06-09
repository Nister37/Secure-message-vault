package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageHistoryItemResponse(UUID id, String message, Instant createdAt) {}
