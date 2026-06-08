import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";
import { resolve } from "node:path";

const apiProxyTarget =
    process.env.VITE_API_PROXY_TARGET ?? "http://localhost:8080";

export default defineConfig({
    plugins: [
        react(),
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
