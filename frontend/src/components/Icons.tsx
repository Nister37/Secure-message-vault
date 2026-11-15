import type { ReactElement } from "react";

export interface IconProps {
    className?: string;
}

export function KeyIcon({ className = "button-icon" }: IconProps): ReactElement {
    return (
        <svg className={className} viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="8" cy="12" r="4" />
            <path d="M12 12h9M18 12v3M15 12v2" />
        </svg>
    );
}

export function LockIcon({ className = "button-icon" }: IconProps): ReactElement {
    return (
        <svg className={className} viewBox="0 0 24 24" aria-hidden="true">
            <rect x="5" y="10" width="14" height="11" rx="2" />
            <path d="M8 10V7a4 4 0 0 1 7.5-2" />
        </svg>
    );
}

export function TrashIcon({ className = "button-icon" }: IconProps): ReactElement {
    return (
        <svg className={className} viewBox="0 0 24 24" aria-hidden="true">
            <path d="M4 7h16M9 7V4h6v3M7 7l1 14h8l1-14M10 11v6M14 11v6" />
        </svg>
    );
}

export function CopyIcon({ className = "button-icon" }: IconProps): ReactElement {
    return (
        <svg className={className} viewBox="0 0 24 24" aria-hidden="true">
            <rect x="8" y="8" width="11" height="12" rx="2" />
            <path d="M16 8V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h2" />
        </svg>
    );
}
