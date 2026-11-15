import { zodResolver } from "@hookform/resolvers/zod";
import { type ReactElement, useLayoutEffect, useRef, useState } from "react";
import { useForm } from "react-hook-form";
import { useAuth } from "../hooks/useAuth";
import { type LoginFormData, loginSchema } from "../types/auth";
import { animateLoginEntrance, shake } from "../ui/animations";
import { errorMessage } from "../ui/feedback";
import { FeedbackMessage } from "./FeedbackMessage";
import { LoadingButton } from "./LoadingButton";

export function LoginPage(): ReactElement | null {
    const { isAuthenticated, login, isLoggingIn } = useAuth();
    const cardRef = useRef<HTMLElement>(null);
    const formRef = useRef<HTMLFormElement>(null);
    const shakeAnimationRef = useRef<{ revert: () => void } | null>(null);
    const [feedback, setFeedback] = useState("");

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<LoginFormData>({
        resolver: zodResolver(loginSchema),
        defaultValues: {
            username: "",
            password: "",
        },
    });

    useLayoutEffect(() => {
        if (isAuthenticated) {
            window.location.replace("encryption.html");
            return;
        }

        animateLoginEntrance(cardRef.current);
    }, [isAuthenticated]);

    if (isAuthenticated) {
        return null;
    }

    async function onSubmit(data: LoginFormData): Promise<void> {
        setFeedback("");
        try {
            await login(data);
        } catch (error) {
            setFeedback(errorMessage(error, "Unable to sign in."));
            shakeAnimationRef.current?.revert();
            shakeAnimationRef.current = shake(formRef.current);
        }
    }

    const validationError = errors.username?.message || errors.password?.message || feedback;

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

                <form ref={formRef} className="form-stack" onSubmit={handleSubmit(onSubmit)}>
                    <div className="form-field">
                        <label htmlFor="username">Username</label>
                        <input
                            id="username"
                            type="text"
                            autoComplete="username"
                            placeholder="Enter your username"
                            {...register("username")}
                        />
                    </div>

                    <div className="form-field">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            autoComplete="current-password"
                            placeholder="Enter your password"
                            {...register("password")}
                        />
                    </div>

                    <FeedbackMessage message={validationError} role="alert" />

                    <LoadingButton
                        className="button button-primary button-full"
                        type="submit"
                        loading={isLoggingIn}
                        loadingLabel="Signing in..."
                    >
                        Sign in
                    </LoadingButton>
                </form>
            </section>
        </main>
    );
}
