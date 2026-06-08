export function showFeedback(element, message, type = "error") {
    element.textContent = message;
    element.className = `feedback feedback-${type}`;
    element.hidden = false;
}

export function clearFeedback(element) {
    element.textContent = "";
    element.hidden = true;
}

export function errorMessage(error, fallback) {
    return error instanceof Error && error.message ? error.message : fallback;
}
