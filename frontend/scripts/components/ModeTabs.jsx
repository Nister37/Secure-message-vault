import { KeyIcon, LockIcon } from "./Icons.jsx";

export function ModeTabs({ activeMode, disabled, onChange }) {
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

function ModeTab({ mode, label, activeMode, disabled, onChange, children }) {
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
