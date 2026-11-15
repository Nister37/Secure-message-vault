import {
    type ReactElement,
    useLayoutEffect,
    useReducer,
    useRef,
} from "react";
import { useAuth } from "../hooks/useAuth";
import {
    initialWorkspaceState,
    workspaceReducer,
} from "../state/workspaceReducer";
import type { MessageMode } from "../types/workspace";
import { animateWorkspaceEntrance } from "../ui/animations";
import { HistoryList } from "./HistoryList";
import { MessageForm } from "./MessageForm";
import { ModeTabs } from "./ModeTabs";
import { ResultCard } from "./ResultCard";
import { WorkspaceHeader } from "./WorkspaceHeader";

export function WorkspacePage(): ReactElement | null {
    const { isAuthenticated, redirectToLogin } = useAuth();
    const [state, dispatch] = useReducer(workspaceReducer, initialWorkspaceState);

    const operationCardRef = useRef<HTMLElement>(null);
    const resultCardRef = useRef<HTMLElement>(null);
    const historyCardRef = useRef<HTMLElement>(null);

    const activeMode = state.activeMode;
    const activeState = state.modes[activeMode];

    useLayoutEffect(() => {
        if (!isAuthenticated) {
            redirectToLogin();
            return;
        }

        animateWorkspaceEntrance({
            operation: operationCardRef.current,
            result: resultCardRef.current,
            history: historyCardRef.current,
        });
    }, [isAuthenticated, redirectToLogin]);

    if (!isAuthenticated) {
        return null;
    }

    function handleModeChange(nextMode: MessageMode): void {
        dispatch({ type: "setMode", mode: nextMode });
    }

    function handleInputChange(input: string): void {
        dispatch({ type: "setInput", input });
    }

    function handleResult(result: string): void {
        dispatch({ type: "setResult", mode: activeMode, result });
    }

    function handleReset(): void {
        dispatch({ type: "resetMode" });
    }

    function handleUseForDecryption(message: string): void {
        dispatch({ type: "setMode", mode: "decrypt" });
        dispatch({ type: "setInput", mode: "decrypt", input: message });
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    return (
        <>
            <a className="skip-link" href="#main-content">
                Skip to content
            </a>

            <WorkspaceHeader />

            <main id="main-content" className="page-shell">
                <section className="page-heading" aria-labelledby="workspace-title">
                    <p className="eyebrow">Message workspace</p>
                    <h1 id="workspace-title">Encrypt and decrypt securely</h1>
                    <p className="muted">
                        Plaintext is encrypted before storage. Only messages owned by your account
                        can be decrypted.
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
                            disabled={false}
                            onChange={handleModeChange}
                        />
                        <MessageForm
                            mode={activeMode}
                            input={activeState.input}
                            onInputChange={handleInputChange}
                            onResult={handleResult}
                            onReset={handleReset}
                        />
                    </section>

                    <ResultCard
                        cardRef={resultCardRef}
                        mode={activeMode}
                        result={activeState.result}
                    />
                </div>

                <HistoryList
                    sectionRef={historyCardRef}
                    onUseForDecryption={handleUseForDecryption}
                />
            </main>
        </>
    );
}
