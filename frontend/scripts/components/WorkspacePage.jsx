import {
    useEffect,
    useLayoutEffect,
    useReducer,
    useRef,
    useState,
} from "react";

import { logout } from "../api/authApi.js";
import {
    decryptMessage,
    encryptMessage,
    getMessageHistory,
} from "../api/messageApi.js";
import {
    clearSession,
    getRememberedUsername,
    redirectToLogin,
} from "../auth/session.js";
import {
    initialWorkspaceState,
    MODES,
    workspaceReducer,
} from "../state/workspaceReducer.js";
import { copyText } from "../utils/clipboard.js";
import { errorMessage } from "../ui/feedback.js";
import {
    animateWorkspaceEntrance,
    navigateWithTransition,
} from "../ui/animations.js";
import { HistoryList } from "./HistoryList.jsx";
import { LoadingButton } from "./LoadingButton.jsx";
import { MessageForm } from "./MessageForm.jsx";
import { ModeTabs } from "./ModeTabs.jsx";
import { ResultCard } from "./ResultCard.jsx";

const EMPTY_FEEDBACK = { message: "", type: "error" };

export function WorkspacePage() {
    const historyCardRef = useRef(null);
    const operationCardRef = useRef(null);
    const resultCardRef = useRef(null);
    const [state, dispatch] = useReducer(
        workspaceReducer,
        initialWorkspaceState,
    );
    const [feedback, setFeedback] = useState(EMPTY_FEEDBACK);
    const [history, setHistory] = useState([]);
    const [historyPage, setHistoryPage] = useState(0);
    const [hasMoreHistory, setHasMoreHistory] = useState(false);
    const [isHistoryLoading, setIsHistoryLoading] = useState(true);
    const [isMoreHistoryLoading, setIsMoreHistoryLoading] = useState(false);
    const [isReady, setIsReady] = useState(false);
    const [isLoggingOut, setIsLoggingOut] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const activeMode = state.activeMode;
    const activeState = state.modes[activeMode];
    const config = {
        ...MODES[activeMode],
        loadingAction: activeMode === "encrypt" ? "Encrypting..." : "Decrypting...",
    };

    async function loadHistory(page = 0, append = false) {
        if (append) {
            setIsMoreHistoryLoading(true);
        } else {
            setIsHistoryLoading(true);
        }

        try {
            const response = await getMessageHistory(page);
            setHistory((currentHistory) => (
                append
                    ? [...currentHistory, ...response.messages]
                    : response.messages
            ));
            setHistoryPage(page);
            setHasMoreHistory(response.hasMore);
            return true;
        } catch (error) {
            if (error.status === 401) {
                redirectToLogin();
                return false;
            }

            setFeedback({
                message: errorMessage(error, "Unable to load message history."),
                type: "error",
            });
            return true;
        } finally {
            if (append) {
                setIsMoreHistoryLoading(false);
            } else {
                setIsHistoryLoading(false);
            }
        }
    }

    useEffect(() => {
        loadHistory().then((canRender) => {
            if (canRender) {
                setIsReady(true);
            }
        });
    }, []);

    useLayoutEffect(() => {
        if (!isReady) {
            return;
        }

        animateWorkspaceEntrance({
            operation: operationCardRef.current,
            result: resultCardRef.current,
            history: historyCardRef.current,
        });
    }, [isReady]);

    if (!isReady) {
        return null;
    }

    function handleModeChange(mode) {
        dispatch({ type: "setMode", mode });
        setFeedback(EMPTY_FEEDBACK);
    }

    function handleInputChange(input) {
        dispatch({ type: "setInput", input });
    }

    function handleUseForDecryption(message) {
        dispatch({ type: "setInput", mode: "decrypt", input: message });
        dispatch({ type: "setMode", mode: "decrypt" });
        setFeedback(EMPTY_FEEDBACK);
    }

    function handleLoadMoreHistory() {
        return loadHistory(historyPage + 1, true);
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setFeedback(EMPTY_FEEDBACK);

        const submittedMode = activeMode;
        const message = state.modes[submittedMode].input;

        if (!message.trim()) {
            setFeedback({ message: "Message is required.", type: "error" });
            return;
        }

        setIsSubmitting(true);

        try {
            const response = submittedMode === "encrypt"
                ? await encryptMessage(message)
                : await decryptMessage(message);
            dispatch({
                type: "setResult",
                mode: submittedMode,
                result: response.message,
            });
            setFeedback({ message: "Operation completed.", type: "success" });

            if (submittedMode === "encrypt") {
                await loadHistory();
            }
        } catch (error) {
            if (error.status === 401) {
                redirectToLogin();
                return;
            }

            setFeedback({
                message: errorMessage(error, "The operation could not be completed."),
                type: "error",
            });
        } finally {
            setIsSubmitting(false);
        }
    }

    function handleReset(event) {
        event.preventDefault();
        dispatch({ type: "resetMode" });
        setFeedback(EMPTY_FEEDBACK);
    }

    async function handleCopy() {
        try {
            await copyText(activeState.result);
            setFeedback({ message: "Result copied.", type: "success" });
            return true;
        } catch {
            setFeedback({ message: "Unable to copy the result.", type: "error" });
            return false;
        }
    }

    async function handleLogout() {
        setIsLoggingOut(true);

        try {
            await logout();
        } finally {
            clearSession();
            await navigateWithTransition("login.html", { replace: true });
        }
    }

    return (
        <>
            <a className="skip-link" href="#main-content">Skip to content</a>

            <header className="site-header">
                <div className="header-inner">
                    <nav className="account-nav" aria-label="Account navigation">
                        <span className="account-name">
                            Signed in as{" "}
                            <strong>{getRememberedUsername() ?? "authenticated user"}</strong>
                        </span>
                        <LoadingButton
                            className="button button-secondary button-small"
                            type="button"
                            loading={isLoggingOut}
                            loadingLabel="Logging out..."
                            onClick={handleLogout}
                        >
                            Log out
                        </LoadingButton>
                    </nav>
                </div>
            </header>

            <main id="main-content" className="page-shell">
                <section className="page-heading" aria-labelledby="workspace-title">
                    <p className="eyebrow">Message workspace</p>
                    <h1 id="workspace-title">Encrypt and decrypt securely</h1>
                    <p className="muted">
                        Plaintext is encrypted before storage. Only messages owned by
                        your account can be decrypted.
                    </p>
                </section>

                <div className="workspace-grid">
                    <section
                        ref={operationCardRef}
                        className="card operation-card"
                        aria-labelledby="operation-title"
                    >
                        <ModeTabs
                            activeMode={activeMode}
                            disabled={isSubmitting}
                            onChange={handleModeChange}
                        />
                        <MessageForm
                            config={config}
                            feedback={feedback}
                            input={activeState.input}
                            isSubmitting={isSubmitting}
                            onInputChange={handleInputChange}
                            onReset={handleReset}
                            onSubmit={handleSubmit}
                        />
                    </section>

                    <ResultCard
                        cardRef={resultCardRef}
                        mode={activeMode}
                        result={activeState.result}
                        onCopy={handleCopy}
                    />
                </div>

                <HistoryList
                    sectionRef={historyCardRef}
                    hasMore={hasMoreHistory}
                    messages={history}
                    isLoading={isHistoryLoading}
                    isLoadingMore={isMoreHistoryLoading}
                    onLoadMore={handleLoadMoreHistory}
                    onUseForDecryption={handleUseForDecryption}
                />
            </main>
        </>
    );
}
