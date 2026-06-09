import { CopyIcon } from "./Icons.jsx";

export function ResultCard({ cardRef, mode, result, onCopy }) {
    const title = mode === "encrypt" ? "Encrypted message" : "Decrypted message";
    const resultType = mode === "encrypt" ? "encrypted" : "decrypted";

    return (
        <aside
            ref={cardRef}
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
                    className="button button-secondary button-full"
                    type="button"
                    aria-label="Copy result"
                    title="Copy result"
                    disabled={!result}
                    onClick={onCopy}
                >
                    <CopyIcon />
                    <span className="copy-label">Copy result</span>
                </button>
            </div>
        </aside>
    );
}
