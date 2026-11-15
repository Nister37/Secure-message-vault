import type { MessageMode, ModeConfig, WorkspaceAction, WorkspaceState } from "../types/workspace";

export const MODES: Record<MessageMode, ModeConfig> = {
    encrypt: {
        title: "Encrypt a message",
        kicker: "New message",
        placeholder: "Enter the text you want to encrypt...",
        help: "Your original text is never stored in the database.",
        action: "Encrypt message",
        loadingAction: "Encrypting...",
        maxLength: 10_000,
    },
    decrypt: {
        title: "Decrypt a message",
        kicker: "Stored message",
        placeholder: "Paste an encrypted message...",
        help: "Only encrypted messages owned by your account can be decrypted.",
        action: "Decrypt message",
        loadingAction: "Decrypting...",
        maxLength: 54_000,
    },
};

export const initialWorkspaceState: WorkspaceState = {
    activeMode: "encrypt",
    modes: {
        encrypt: { input: "", result: "" },
        decrypt: { input: "", result: "" },
    },
};

export function workspaceReducer(
    state: WorkspaceState,
    action: WorkspaceAction
): WorkspaceState {
    switch (action.type) {
        case "setMode":
            return { ...state, activeMode: action.mode };
        case "setInput":
            return updateMode(state, action.mode ?? state.activeMode, {
                input: action.input,
            });
        case "setResult":
            return updateMode(state, action.mode ?? state.activeMode, {
                result: action.result,
            });
        case "resetMode":
            return updateMode(state, action.mode ?? state.activeMode, {
                input: "",
                result: "",
            });
        default:
            return state;
    }
}

function updateMode(
    state: WorkspaceState,
    mode: MessageMode,
    patch: Partial<WorkspaceState["modes"][MessageMode]>
): WorkspaceState {
    return {
        ...state,
        modes: {
            ...state.modes,
            [mode]: {
                ...state.modes[mode],
                ...patch,
            },
        },
    };
}
