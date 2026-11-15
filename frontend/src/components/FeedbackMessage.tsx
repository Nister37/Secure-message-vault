import type { ReactElement } from "react";

export interface FeedbackMessageProps {
    message?: string;
    type?: "error" | "success" | "info";
    role?: "status" | "alert";
}

export function FeedbackMessage({
    message,
    type = "error",
    role = "status",
}: FeedbackMessageProps): ReactElement | null {
    if (!message) {
        return null;
    }

    return (
        <p className={`feedback feedback-${type}`} role={role}>
            {message}
        </p>
    );
}
