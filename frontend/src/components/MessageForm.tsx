import { zodResolver } from "@hookform/resolvers/zod";
import { type ReactElement, useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { useMessageOperations } from "../hooks/useMessageOperations";
import { MODES } from "../state/workspaceReducer";
import {
    type DecryptMessageFormData,
    type EncryptMessageFormData,
    decryptMessageSchema,
    encryptMessageSchema,
} from "../types/message";
import type { FeedbackState, MessageMode } from "../types/workspace";
import { errorMessage } from "../ui/feedback";
import { FeedbackMessage } from "./FeedbackMessage";
import { TrashIcon } from "./Icons";
import { LoadingButton } from "./LoadingButton";

export interface MessageFormProps {
    mode: MessageMode;
    input: string;
    onInputChange: (value: string) => void;
    onResult: (result: string) => void;
    onReset: () => void;
}

export function MessageForm({
    mode,
    input,
    onInputChange,
    onResult,
    onReset,
}: MessageFormProps): ReactElement {
    const config = MODES[mode];
    const { executeOperation, isSubmitting } = useMessageOperations();
    const [feedback, setFeedback] = useState<FeedbackState>({ message: "", type: "error" });

    const activeSchema = mode === "encrypt" ? encryptMessageSchema : decryptMessageSchema;

    const {
        register,
        handleSubmit,
        reset,
        watch,
        formState: { errors },
    } = useForm<EncryptMessageFormData | DecryptMessageFormData>({
        resolver: zodResolver(activeSchema),
        values: { message: input },
    });

    useEffect(() => {
        setFeedback({ message: "", type: "error" });
    }, [mode]);

    async function onFormSubmit(data: { message: string }): Promise<void> {
        try {
            const result = await executeOperation(mode, data.message);
            setFeedback({ message: "Operation completed.", type: "success" });
            onResult(result);
        } catch (error) {
            setFeedback({
                message: errorMessage(error, "The operation could not be completed."),
                type: "error",
            });
        }
    }

    function handleReset(): void {
        setFeedback({ message: "", type: "error" });
        reset({ message: "" });
        onReset();
    }

    const currentMessage = watch("message") ?? "";
    const validationError = errors.message?.message || feedback.message;
    const feedbackType = errors.message ? "error" : feedback.type;

    return (
        <div className="card-content">
            <div className="section-heading">
                <div>
                    <p className="eyebrow">{config.kicker}</p>
                    <h2 id="operation-title">{config.title}</h2>
                </div>
                <span className="character-count">
                    {currentMessage.length.toLocaleString()} / {config.maxLength.toLocaleString()}
                </span>
            </div>

            <form
                className="form-stack"
                onSubmit={handleSubmit(onFormSubmit)}
                onReset={(e) => {
                    e.preventDefault();
                    handleReset();
                }}
            >
                <div className="form-field">
                    <label htmlFor="message">Message</label>
                    <textarea
                        id="message"
                        rows={9}
                        placeholder={config.placeholder}
                        maxLength={config.maxLength}
                        {...register("message", {
                            onChange: (e) => {
                                onInputChange(e.target.value);
                                if (feedback.message) {
                                    setFeedback({ message: "", type: "error" });
                                }
                            },
                        })}
                    />
                    <p className="field-help">{config.help}</p>
                </div>

                <FeedbackMessage message={validationError} type={feedbackType} />

                <div className="form-actions">
                    <LoadingButton
                        className="button button-primary"
                        type="submit"
                        loading={isSubmitting}
                        loadingLabel={config.loadingAction}
                    >
                        {config.action}
                    </LoadingButton>
                    <button
                        className="button button-ghost icon-button"
                        type="reset"
                        disabled={isSubmitting}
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
