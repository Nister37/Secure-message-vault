import type { AuthUser } from "../types/auth";
import { jsonRequest, request } from "./httpClient";

export function login(username: string, password: string): Promise<AuthUser> {
    return jsonRequest<AuthUser>("/api/auth/login", "POST", { username, password }) as Promise<AuthUser>;
}

export function logout(): Promise<null> {
    return request<null>("/api/auth/logout", { method: "POST" });
}
