package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto;

import java.util.List;

public record MessageHistoryResponse(
        List<MessageHistoryItemResponse> messages,
        boolean hasMore
) {}
