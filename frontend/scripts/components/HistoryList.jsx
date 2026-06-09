import { useState } from "react";

import { formatDateTime } from "../utils/formatDateTime.js";
import { LoadingButton } from "./LoadingButton.jsx";

export function HistoryList({
    sectionRef,
    hasMore,
    messages,
    isLoading,
    isLoadingMore,
    onLoadMore,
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
                {hasMore && (
                    <LoadingButton
                        className="button button-secondary history-load-more"
                        type="button"
                        loading={isLoadingMore}
                        loadingLabel="Loading..."
                        onClick={onLoadMore}
                    >
                        Load more
                    </LoadingButton>
                )}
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
        <HistoryItem
            key={message.id}
            message={message}
            onUseForDecryption={onUseForDecryption}
        />
    ));
}

function HistoryItem({ message, onUseForDecryption }) {
    const [isExpanded, setIsExpanded] = useState(false);
    const previewTitle = isExpanded
        ? "Collapse encrypted message"
        : "Show full encrypted message";

    return (
        <article className="history-item">
            <div className="history-copy">
                <button
                    className={`encrypted-preview ${
                        isExpanded ? "encrypted-preview-expanded" : ""
                    }`}
                    type="button"
                    aria-expanded={isExpanded}
                    title={previewTitle}
                    onClick={() => setIsExpanded((expanded) => !expanded)}
                >
                    {message.message}
                </button>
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
    );
}
