import type { ReactElement, ReactNode } from "react";
import type { MessageMode } from "../types/workspace";
import { KeyIcon, LockIcon } from "./Icons";

export interface ModeTabsProps {
    activeMode: MessageMode;
    disabled?: boolean;
    onChange: (mode: MessageMode) => void;
}

export function ModeTabs({ activeMode, disabled, onChange }: ModeTabsProps): ReactElement {
    return (
        <div
            className="mode-tabs"
            role="tablist"
            aria-label="Message operation"
            data-active-mode={activeMode}
        >
            <ModeTab
                mode="encrypt"
                label="Encrypt"
                activeMode={activeMode}
                disabled={disabled}
                onChange={onChange}
            >
                <KeyIcon className="button-icon mode-icon" />
            </ModeTab>
            <ModeTab
                mode="decrypt"
                label="Decrypt"
                activeMode={activeMode}
                disabled={disabled}
                onChange={onChange}
            >
                <LockIcon className="button-icon mode-icon" />
            </ModeTab>
        </div>
    );
}

interface ModeTabProps {
    mode: MessageMode;
    label: string;
    activeMode: MessageMode;
    disabled?: boolean;
    onChange: (mode: MessageMode) => void;
    children: ReactNode;
}

function ModeTab({
    mode,
    label,
    activeMode,
    disabled,
    onChange,
    children,
}: ModeTabProps): ReactElement {
    const isActive = mode === activeMode;

    return (
        <button
            className={`mode-tab ${isActive ? "mode-tab-active" : ""}`}
            type="button"
            role="tab"
            aria-selected={isActive}
            aria-label={label}
            disabled={disabled}
            onClick={() => onChange(mode)}
        >
            {children}
            <span className="mode-label">{label}</span>
        </button>
    );
}
