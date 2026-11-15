import type { CsrfTokenResponse } from "../types/auth";

export class ApiError extends Error {
    readonly status: number;
    readonly code: string;
    readonly fieldErrors: Record<string, string>;

    constructor(
        status: number,
        code: string,
        message: string,
        fieldErrors: Record<string, string> = {}
    ) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.code = code;
        this.fieldErrors = fieldErrors;
    }
}

const CSRF_ENDPOINT = "/api/csrf";
const UNSAFE_METHODS = new Set(["POST", "PUT", "PATCH", "DELETE"]);

export async function request<T = unknown>(
    path: string,
    options: RequestInit = {}
): Promise<T | null> {
    const method = (options.method ?? "GET").toUpperCase();
    const csrfHeaders = await getCsrfHeaders(method);

    const response = await fetch(path, {
        credentials: "include",
        ...options,
        headers: {
            Accept: "application/json",
            ...options.headers,
            ...csrfHeaders,
        },
    });

    if (response.status === 204) {
        return null;
    }

    const isJson = response.headers
        .get("content-type")
        ?.includes("application/json");
    const body = isJson ? await response.json() : null;

    if (!response.ok) {
        throw new ApiError(
            response.status,
            body?.code ?? "REQUEST_FAILED",
            body?.message ?? `Request failed with status ${response.status}`,
            body?.fieldErrors ?? {}
        );
    }

    return body as T;
}

export function jsonRequest<T = unknown>(
    path: string,
    method: string,
    body: unknown
): Promise<T | null> {
    return request<T>(path, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
    });
}

async function getCsrfHeaders(method: string): Promise<Record<string, string>> {
    if (!UNSAFE_METHODS.has(method)) {
        return {};
    }

    const response = await fetch(CSRF_ENDPOINT, {
        credentials: "include",
        headers: {
            Accept: "application/json",
        },
    });

    if (!response.ok) {
        throw new ApiError(
            response.status,
            "CSRF_TOKEN_UNAVAILABLE",
            `Request failed with status ${response.status}`
        );
    }

    const csrf = (await response.json()) as Partial<CsrfTokenResponse>;
    if (!csrf.headerName || !csrf.token) {
        throw new ApiError(
            response.status,
            "CSRF_TOKEN_UNAVAILABLE",
            "CSRF token response is incomplete"
        );
    }

    return {
        [csrf.headerName]: csrf.token,
    };
}
