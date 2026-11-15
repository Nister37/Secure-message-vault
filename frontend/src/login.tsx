import { QueryClientProvider } from "@tanstack/react-query";
import { createRoot } from "react-dom/client";
import { queryClient } from "./api/queryClient";
import { LoginPage } from "./components/LoginPage";
import "./styles/main.css";

const rootElement = document.querySelector("#root");
if (rootElement) {
    createRoot(rootElement).render(
        <QueryClientProvider client={queryClient}>
            <LoginPage />
        </QueryClientProvider>
    );
}
