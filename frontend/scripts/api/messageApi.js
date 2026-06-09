import { jsonRequest, request } from "./httpClient.js";

export function encryptMessage(message) {
    return jsonRequest("/api/messages/encrypt", "POST", { message });
}

export function decryptMessage(message) {
    return jsonRequest("/api/messages/decrypt", "POST", { message });
}

export function getMessageHistory(page = 0) {
    const query = new URLSearchParams({ page: String(page) });
    return request(`/api/messages?${query}`);
}
