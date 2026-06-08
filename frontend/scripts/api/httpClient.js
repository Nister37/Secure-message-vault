export class ApiError extends Error {
    constructor(status, code, message, fieldErrors = {}) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.code = code;
        this.fieldErrors = fieldErrors;
    }
}

export async function request(path, options = {}) {
    const response = await fetch(path, {
        credentials: "include",
        ...options,
        headers: {
            Accept: "application/json",
            ...options.headers,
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
            body?.fieldErrors,
        );
    }

    return body;
}

export function jsonRequest(path, method, body) {
    return request(path, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
    });
}
