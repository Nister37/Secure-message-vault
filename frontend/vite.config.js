import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";
import { resolve } from "node:path";

const apiProxyTarget =
    process.env.VITE_API_PROXY_TARGET ?? "http://localhost:8080";

const securityHeaders = {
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

function applySecurityHeaders(response) {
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
                    applySecurityHeaders(response);
                    next();
                });
            },
            configurePreviewServer(server) {
                server.middlewares.use((_request, response, next) => {
                    applySecurityHeaders(response);
                    next();
                });
            },
        },
        {
            name: "redirect-root-to-login",
            configureServer(server) {
                server.middlewares.use((request, response, next) => {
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
                login: resolve(import.meta.dirname, "login.html"),
                encryption: resolve(import.meta.dirname, "encryption.html"),
            },
        },
    },
});
