import { login } from "../api/authApi.js";
import {
    getRememberedUsername,
    rememberUsername,
} from "../auth/session.js";
import { clearFeedback, errorMessage, showFeedback } from "../ui/feedback.js";

if (getRememberedUsername()) {
    window.location.replace("encryption.html");
}

const form = document.querySelector("#login-form");
const submit = document.querySelector("#login-submit");
const feedback = document.querySelector("#login-feedback");

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearFeedback(feedback);

    if (!form.reportValidity()) {
        return;
    }

    submit.disabled = true;
    submit.textContent = "Signing in...";

    const data = new FormData(form);

    try {
        const user = await login(data.get("username"), data.get("password"));
        rememberUsername(user.username);
        window.location.assign("encryption.html");
    } catch (error) {
        showFeedback(feedback, errorMessage(error, "Unable to sign in."));
    } finally {
        submit.disabled = false;
        submit.textContent = "Sign in";
    }
});
