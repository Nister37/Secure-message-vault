import { type ReactElement, type RefObject, useEffect } from "react";
import { useClipboard } from "../hooks/useClipboard";
import type { MessageMode } from "../types/workspace";
import { CopyIcon } from "./Icons";

export interface ResultCardProps {
    cardRef?: RefObject<HTMLElement | null>;
    mode: MessageMode;
    result: string;
}

export function ResultCard({
    cardRef,
    mode,
    result,
}: ResultCardProps): ReactElement {
    const { copied, copy } = useClipboard();
    const title = mode === "encrypt" ? "Encrypted message" : "Decrypted message";
    const resultType = mode === "encrypt" ? "encrypted" : "decrypted";

    useEffect(() => {
        // Reset or react when result changes if needed
    }, [mode, result]);

    return (
        <aside
            ref={cardRef as RefObject<HTMLElement>}
            className="card result-card"
            aria-labelledby="result-title"
        >
            <div className="card-content">
                <p className="eyebrow">Result</p>
                <h2 id="result-title">{title}</h2>
                <div
                    className={`result-placeholder ${result ? "result-has-value" : ""}`}
                    aria-live="polite"
                >
                    {result ? (
                        <p className="result-value">{result}</p>
                    ) : (
                        <>
                            <span className="result-icon result-sleep" aria-hidden="true">
                                Zzz
                            </span>
                            <p>Your {resultType} result will appear here.</p>
                        </>
                    )}
                </div>
                <button
                    className={`button button-secondary button-full ${
                        copied ? "button-copied" : ""
                    }`}
                    type="button"
                    aria-label={copied ? "Result copied" : "Copy result"}
                    title={copied ? "Result copied" : "Copy result"}
                    disabled={!result}
                    onClick={() => copy(result)}
                >
                    <CopyIcon />
                    <span className="copy-label">
                        {copied ? "Copied" : "Copy result"}
                    </span>
                </button>
            </div>
        </aside>
    );
}
