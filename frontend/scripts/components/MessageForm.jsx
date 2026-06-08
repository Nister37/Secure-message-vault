import { FeedbackMessage } from "./FeedbackMessage.jsx";
import { TrashIcon } from "./Icons.jsx";

export function MessageForm({
    config,
    feedback,
    input,
    isSubmitting,
    onInputChange,
    onReset,
    onSubmit,
}) {
    return (
        <div className="card-content">
            <div className="section-heading">
                <div>
                    <p className="eyebrow">{config.kicker}</p>
                    <h2 id="operation-title">{config.title}</h2>
                </div>
                <span className="character-count">
                    {input.length.toLocaleString()} / {config.maxLength.toLocaleString()}
                </span>
            </div>

            <form className="form-stack" onSubmit={onSubmit} onReset={onReset}>
                <div className="form-field">
                    <label htmlFor="message">Message</label>
                    <textarea
                        id="message"
                        name="message"
                        rows="9"
                        placeholder={config.placeholder}
                        maxLength={config.maxLength}
                        value={input}
                        onChange={(event) => onInputChange(event.target.value)}
                        required
                    />
                    <p className="field-help">{config.help}</p>
                </div>

                <FeedbackMessage message={feedback.message} type={feedback.type} />

                <div className="form-actions">
                    <button
                        className="button button-primary"
                        type="submit"
                        disabled={isSubmitting}
                    >
                        {isSubmitting ? config.loadingAction : config.action}
                    </button>
                    <button
                        className="button button-ghost icon-button"
                        type="reset"
                        aria-label="Clear message"
                        title="Clear message"
                    >
                        <TrashIcon />
                    </button>
                </div>
            </form>
        </div>
    );
}
