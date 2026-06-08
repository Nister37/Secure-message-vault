import { formatDateTime } from "../utils/formatDateTime.js";

export function renderHistory(container, count, messages, onDecrypt) {
    container.replaceChildren();
    count.textContent = `${messages.length} ${messages.length === 1 ? "message" : "messages"}`;

    if (messages.length === 0) {
        const empty = document.createElement("p");
        empty.className = "history-empty";
        empty.textContent = "No encrypted messages yet.";
        container.append(empty);
        return;
    }

    messages.forEach((message) => {
        const item = document.createElement("article");
        item.className = "history-item";

        const copy = document.createElement("div");
        copy.className = "history-copy";

        const preview = document.createElement("p");
        preview.className = "encrypted-preview";
        preview.textContent = message.message;
        preview.title = message.message;

        const time = document.createElement("time");
        time.dateTime = message.createdAt;
        time.textContent = formatDateTime(message.createdAt);

        const button = document.createElement("button");
        button.className = "button button-ghost button-small";
        button.type = "button";
        button.textContent = "Use for decryption";
        button.addEventListener("click", () => onDecrypt(message.message));

        copy.append(preview, time);
        item.append(copy, button);
        container.append(item);
    });
}

export function renderHistoryLoading(container, count) {
    count.textContent = "";
    container.replaceChildren();
    const loading = document.createElement("p");
    loading.className = "history-empty";
    loading.textContent = "Loading message history...";
    container.append(loading);
}
