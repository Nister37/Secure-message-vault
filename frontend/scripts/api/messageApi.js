import { jsonRequest, request } from "./httpClient.js";

export function encryptMessage(message) {
    return jsonRequest("/api/messages/encrypt", "POST", { message });
}

export function decryptMessage(message) {
    return jsonRequest("/api/messages/decrypt", "POST", { message });
}

export function getMessageHistory() {
    return request("/api/messages");
}
