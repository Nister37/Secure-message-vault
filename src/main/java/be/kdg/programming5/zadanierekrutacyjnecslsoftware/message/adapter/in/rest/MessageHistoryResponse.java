package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.rest;

import java.util.List;

public record MessageHistoryResponse(
        List<MessageHistoryItemResponse> messages,
        boolean hasMore
) {
}
