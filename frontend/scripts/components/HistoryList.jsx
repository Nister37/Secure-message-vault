import { formatDateTime } from "../utils/formatDateTime.js";

export function HistoryList({
    sectionRef,
    messages,
    isLoading,
    onUseForDecryption,
}) {
    return (
        <section
            ref={sectionRef}
            className="card history-card"
            aria-labelledby="history-title"
        >
            <div className="card-content">
                <div className="section-heading history-heading">
                    <div>
                        <p className="eyebrow">Recent activity</p>
                        <h2 id="history-title">Encrypted message history</h2>
                    </div>
                    <span className="history-count">
                        {messages.length > 0
                            ? `${messages.length} ${messages.length === 1 ? "message" : "messages"}`
                            : ""}
                    </span>
                </div>

                <div className="history-list">
                    <HistoryContent
                        isLoading={isLoading}
                        messages={messages}
                        onUseForDecryption={onUseForDecryption}
                    />
                </div>
            </div>
        </section>
    );
}

function HistoryContent({ isLoading, messages, onUseForDecryption }) {
    if (isLoading) {
        return <p className="history-empty">Loading message history...</p>;
    }

    if (messages.length === 0) {
        return <p className="history-empty">No encrypted messages yet.</p>;
    }

    return messages.map((message) => (
        <article className="history-item" key={message.id}>
            <div className="history-copy">
                <p className="encrypted-preview" title={message.message}>
                    {message.message}
                </p>
                <time dateTime={message.createdAt}>
                    {formatDateTime(message.createdAt)}
                </time>
            </div>
            <button
                className="button button-ghost button-small"
                type="button"
                onClick={() => onUseForDecryption(message.message)}
            >
                Use for decryption
            </button>
        </article>
    ));
}
