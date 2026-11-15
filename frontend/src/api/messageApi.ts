import type { MessageHistoryResponse, MessageResponse } from "../types/message";
import { jsonRequest, request } from "./httpClient";

export function encryptMessage(message: string): Promise<MessageResponse> {
    return jsonRequest<MessageResponse>("/api/messages/encrypt", "POST", { message }) as Promise<MessageResponse>;
}

export function decryptMessage(message: string): Promise<MessageResponse> {
    return jsonRequest<MessageResponse>("/api/messages/decrypt", "POST", { message }) as Promise<MessageResponse>;
}

export function getMessageHistory(page = 0): Promise<MessageHistoryResponse> {
    const query = new URLSearchParams({ page: String(page) });
    return request<MessageHistoryResponse>(`/api/messages?${query}`) as Promise<MessageHistoryResponse>;
}
