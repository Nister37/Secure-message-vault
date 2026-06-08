export function FeedbackMessage({ message, type = "error", role = "status" }) {
    if (!message) {
        return null;
    }

    return (
        <p className={`feedback feedback-${type}`} role={role}>
            {message}
        </p>
    );
}
