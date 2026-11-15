import react from "@vitejs/plugin-react";
import { type IncomingMessage, type ServerResponse } from "node:http";
import { resolve } from "node:path";
import { defineConfig } from "vite";

const apiProxyTarget =
    process.env.VITE_API_PROXY_TARGET ?? "http://localhost:8080";

const securityHeaders: Record<string, string> = {
    "Content-Security-Policy": [
        "default-src 'self'",
        "script-src 'self' 'unsafe-inline' 'unsafe-eval'",
        "style-src 'self' 'unsafe-inline'",
        "connect-src 'self' ws: http://localhost:8080 http://127.0.0.1:8080",
        "img-src 'self' data:",
        "font-src 'self' data:",
        "object-src 'none'",
        "base-uri 'none'",
        "frame-ancestors 'none'",
        "form-action 'self'",
    ].join("; "),
    "Cross-Origin-Opener-Policy": "same-origin",
    "Cross-Origin-Resource-Policy": "same-origin",
    "Permissions-Policy": "camera=(), microphone=(), geolocation=()",
    "Referrer-Policy": "no-referrer",
    "X-Content-Type-Options": "nosniff",
};

function applySecurityHeaders(response: ServerResponse): void {
    Object.entries(securityHeaders).forEach(([name, value]) => {
        response.setHeader(name, value);
    });
}

export default defineConfig({
    plugins: [
        react(),
        {
            name: "security-headers",
            configureServer(server) {
                server.middlewares.use((_request, response, next) => {
                    applySecurityHeaders(response as ServerResponse);
                    next();
                });
            },
            configurePreviewServer(server) {
                server.middlewares.use((_request, response, next) => {
                    applySecurityHeaders(response as ServerResponse);
                    next();
                });
            },
        },
        {
            name: "redirect-root-to-login",
            configureServer(server) {
                server.middlewares.use((request: IncomingMessage, response: ServerResponse, next: () => void) => {
                    if (request.url?.split("?")[0] !== "/") {
                        next();
                        return;
                    }

                    response.statusCode = 302;
                    response.setHeader("Location", "/login.html");
                    response.end();
                });
            },
        },
    ],
    server: {
        port: 5173,
        proxy: {
            "/api": apiProxyTarget,
        },
    },
    build: {
        rollupOptions: {
            input: {
                login: resolve(__dirname, "login.html"),
                encryption: resolve(__dirname, "encryption.html"),
            },
        },
    },
});
