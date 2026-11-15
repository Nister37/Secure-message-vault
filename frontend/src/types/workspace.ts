export type MessageMode = "encrypt" | "decrypt";

export interface ModeConfig {
    title: string;
    kicker: string;
    placeholder: string;
    help: string;
    action: string;
    loadingAction: string;
    maxLength: number;
}

export interface ModeData {
    input: string;
    result: string;
}

export interface WorkspaceState {
    activeMode: MessageMode;
    modes: Record<MessageMode, ModeData>;
}

export type WorkspaceAction =
    | { type: "setMode"; mode: MessageMode }
    | { type: "setInput"; input: string; mode?: MessageMode }
    | { type: "setResult"; result: string; mode?: MessageMode }
    | { type: "resetMode"; mode?: MessageMode };

export interface FeedbackState {
    message: string;
    type: "error" | "success" | "info";
}
