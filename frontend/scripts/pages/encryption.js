import { logout } from "../api/authApi.js";
import {
    decryptMessage,
    encryptMessage,
    getMessageHistory,
} from "../api/messageApi.js";
import {
    getRememberedUsername,
    redirectToLogin,
    clearSession,
} from "../auth/session.js";
import { copyText } from "../utils/clipboard.js";
import { clearFeedback, errorMessage, showFeedback } from "../ui/feedback.js";
import { renderHistory, renderHistoryLoading } from "../ui/historyView.js";
import { createWorkspaceView } from "../ui/workspaceView.js";

const elements = {
    username: document.querySelector("#account-username"),
    logout: document.querySelector("#logout-button"),
    tabs: [...document.querySelectorAll("[data-mode]")],
    kicker: document.querySelector("#operation-kicker"),
    title: document.querySelector("#operation-title"),
    form: document.querySelector("#message-form"),
    input: document.querySelector("#message"),
    help: document.querySelector("#message-help"),
    count: document.querySelector("#character-count"),
    submit: document.querySelector("#message-submit"),
    feedback: document.querySelector("#workspace-feedback"),
    resultTitle: document.querySelector("#result-title"),
    resultContent: document.querySelector("#result-content"),
    copy: document.querySelector("#copy-result"),
    history: document.querySelector("#history-list"),
    historyCount: document.querySelector("#history-count"),
};

const view = createWorkspaceView(elements);
elements.username.textContent = getRememberedUsername() ?? "authenticated user";

async function loadHistory() {
    renderHistoryLoading(elements.history, elements.historyCount);

    try {
        const response = await getMessageHistory();
        renderHistory(
            elements.history,
            elements.historyCount,
            response.messages,
            view.useForDecryption,
        );
        return true;
    } catch (error) {
        if (error.status === 401) {
            redirectToLogin();
            return false;
        }
        elements.history.replaceChildren();
        showFeedback(
            elements.feedback,
            errorMessage(error, "Unable to load message history."),
        );
        return true;
    }
}

elements.tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
        view.setMode(tab.dataset.mode);
        clearFeedback(elements.feedback);
    });
});

elements.input.addEventListener("input", view.updateCount);

elements.form.addEventListener("reset", (event) => {
    event.preventDefault();
    view.resetCurrentMode();
    clearFeedback(elements.feedback);
});

elements.form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearFeedback(elements.feedback);

    const submittedMode = view.getMode();
    const message = elements.input.value;
    if (!message.trim()) {
        elements.input.setCustomValidity("Message is required.");
        elements.input.reportValidity();
        elements.input.setCustomValidity("");
        return;
    }

    elements.submit.disabled = true;
    elements.tabs.forEach((tab) => {
        tab.disabled = true;
    });
    elements.submit.textContent =
        submittedMode === "encrypt" ? "Encrypting..." : "Decrypting...";

    try {
        const response = submittedMode === "encrypt"
            ? await encryptMessage(message)
            : await decryptMessage(message);
        view.showResult(response.message, submittedMode);
        showFeedback(elements.feedback, "Operation completed.", "success");

        if (submittedMode === "encrypt") {
            await loadHistory();
        }
    } catch (error) {
        if (error.status === 401) {
            redirectToLogin();
            return;
        }
        showFeedback(
            elements.feedback,
            errorMessage(error, "The operation could not be completed."),
        );
    } finally {
        const mode = view.getMode();
        elements.submit.disabled = false;
        elements.tabs.forEach((tab) => {
            tab.disabled = false;
        });
        elements.submit.textContent =
            mode === "encrypt" ? "Encrypt message" : "Decrypt message";
    }
});

elements.copy.addEventListener("click", async () => {
    try {
        await copyText(view.getResult());
        showFeedback(elements.feedback, "Result copied.", "success");
    } catch {
        showFeedback(elements.feedback, "Unable to copy the result.");
    }
});

elements.logout.addEventListener("click", async () => {
    elements.logout.disabled = true;
    try {
        await logout();
    } finally {
        clearSession();
        window.location.replace("login.html");
    }
});

view.setMode("encrypt");

async function initializeWorkspace() {
    const canRenderWorkspace = await loadHistory();
    if (canRenderWorkspace) {
        document.body.hidden = false;
    }
}

initializeWorkspace();
