import { createWorkspaceState } from "../state/workspaceState.js";

const MODES = {
    encrypt: {
        title: "Encrypt a message",
        kicker: "New message",
        placeholder: "Enter the text you want to encrypt...",
        help: "Your original text is never stored in the database.",
        action: "Encrypt message",
        resultTitle: "Encrypted message",
        maxLength: 10_000,
    },
    decrypt: {
        title: "Decrypt a message",
        kicker: "Stored message",
        placeholder: "Paste an encrypted message...",
        help: "Only encrypted messages owned by your account can be decrypted.",
        action: "Decrypt message",
        resultTitle: "Decrypted message",
        maxLength: 54_000,
    },
};

export function createWorkspaceView(elements) {
    const state = createWorkspaceState();

    function setMode(nextMode) {
        state.setActiveMode(nextMode);
        const config = MODES[nextMode];
        const modeState = state.getMode();

        elements.tabs.forEach((tab) => {
            const active = tab.dataset.mode === nextMode;
            tab.classList.toggle("mode-tab-active", active);
            tab.setAttribute("aria-selected", String(active));
        });

        elements.kicker.textContent = config.kicker;
        elements.title.textContent = config.title;
        elements.input.placeholder = config.placeholder;
        elements.input.maxLength = config.maxLength;
        elements.help.textContent = config.help;
        elements.submit.textContent = config.action;
        elements.resultTitle.textContent = config.resultTitle;
        elements.input.value = modeState.input;
        updateCount();
        renderResult();
    }

    function updateCount() {
        const mode = state.getActiveMode();
        state.setInput(elements.input.value);
        elements.count.textContent =
            `${elements.input.value.length.toLocaleString()} / ${MODES[mode].maxLength.toLocaleString()}`;
    }

    function renderResult() {
        const mode = state.getActiveMode();
        const { result } = state.getMode();

        if (!result) {
            elements.resultContent.classList.remove("result-has-value");
            elements.resultContent.innerHTML = `
                <span class="result-icon result-sleep" aria-hidden="true">Zzz</span>
                <p>Your ${mode === "encrypt" ? "encrypted" : "decrypted"} result will appear here.</p>
            `;
            elements.copy.disabled = true;
            return;
        }

        elements.resultContent.classList.add("result-has-value");
        elements.resultContent.replaceChildren();
        const output = document.createElement("p");
        output.className = "result-value";
        output.textContent = result;
        elements.resultContent.append(output);
        elements.copy.disabled = false;
    }

    function showResult(value, mode = state.getActiveMode()) {
        state.setResult(value, mode);
        if (mode === state.getActiveMode()) {
            renderResult();
        }
    }

    function resetCurrentMode() {
        state.reset();
        elements.input.value = "";
        updateCount();
        renderResult();
    }

    function useForDecryption(value) {
        state.setInput(value, "decrypt");
        setMode("decrypt");
        elements.input.focus();
    }

    return {
        getMode: state.getActiveMode,
        getResult: () => state.getMode().result,
        setMode,
        updateCount,
        showResult,
        resetCurrentMode,
        useForDecryption,
    };
}
