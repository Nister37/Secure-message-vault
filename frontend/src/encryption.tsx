import { QueryClientProvider } from "@tanstack/react-query";
import { createRoot } from "react-dom/client";
import { queryClient } from "./api/queryClient";
import { WorkspacePage } from "./components/WorkspacePage";
import "./styles/main.css";

const rootElement = document.querySelector("#root");
if (rootElement) {
    createRoot(rootElement).render(
        <QueryClientProvider client={queryClient}>
            <WorkspacePage />
        </QueryClientProvider>
    );
}
