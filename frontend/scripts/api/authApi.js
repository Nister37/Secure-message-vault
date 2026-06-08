import { jsonRequest, request } from "./httpClient.js";

export function login(username, password) {
    return jsonRequest("/api/auth/login", "POST", { username, password });
}

export function logout() {
    return request("/api/auth/logout", { method: "POST" });
}
