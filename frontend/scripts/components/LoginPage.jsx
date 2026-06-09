import { useLayoutEffect, useRef, useState } from "react";

import { login } from "../api/authApi.js";
import {
    getRememberedUsername,
    rememberUsername,
} from "../auth/session.js";
import { errorMessage } from "../ui/feedback.js";
import {
    animateLoginEntrance,
    navigateWithTransition,
    shake,
} from "../ui/animations.js";
import { FeedbackMessage } from "./FeedbackMessage.jsx";
import { LoadingButton } from "./LoadingButton.jsx";

export function LoginPage() {
    const hasRememberedUser = getRememberedUsername();
    const cardRef = useRef(null);
    const formRef = useRef(null);
    const shakeAnimationRef = useRef(null);
    const [feedback, setFeedback] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);

    useLayoutEffect(() => {
        if (hasRememberedUser) {
            window.location.replace("encryption.html");
            return;
        }

        animateLoginEntrance(cardRef.current);
    }, [hasRememberedUser]);

    if (hasRememberedUser) {
        return null;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setFeedback("");

        const form = event.currentTarget;
        if (!form.reportValidity()) {
            return;
        }

        const data = new FormData(form);
        setIsSubmitting(true);

        try {
            const user = await login(data.get("username"), data.get("password"));
            rememberUsername(user.username);
            await navigateWithTransition("encryption.html");
        } catch (error) {
            setFeedback(errorMessage(error, "Unable to sign in."));
            shakeAnimationRef.current?.revert();
            shakeAnimationRef.current = shake(formRef.current);
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <main className="auth-layout">
            <section
                ref={cardRef}
                className="auth-card"
                aria-labelledby="login-title"
            >
                <h2 id="login-title">Sign in to your account</h2>
                <p className="muted">
                    Enter your credentials to open the message workspace.
                </p>

                <form ref={formRef} className="form-stack" onSubmit={handleSubmit}>
                    <div className="form-field">
                        <label htmlFor="username">Username</label>
                        <input
                            id="username"
                            name="username"
                            type="text"
                            autoComplete="username"
                            placeholder="Enter your username"
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            name="password"
                            type="password"
                            autoComplete="current-password"
                            placeholder="Enter your password"
                            required
                        />
                    </div>

                    <FeedbackMessage message={feedback} role="alert" />

                    <LoadingButton
                        className="button button-primary button-full"
                        type="submit"
                        loading={isSubmitting}
                        loadingLabel="Signing in..."
                    >
                        Sign in
                    </LoadingButton>
                </form>
            </section>
        </main>
    );
}
