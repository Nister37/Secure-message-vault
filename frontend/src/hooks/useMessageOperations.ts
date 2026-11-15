import { useMutation, useQueryClient } from "@tanstack/react-query";
import { ApiError } from "../api/httpClient";
import { decryptMessage, encryptMessage } from "../api/messageApi";
import { redirectToLogin } from "../auth/session";
import type { MessageMode } from "../types/workspace";
import { MESSAGE_HISTORY_QUERY_KEY } from "./useMessageHistory";

export function useMessageOperations() {
    const queryClient = useQueryClient();

    const encryptMutation = useMutation({
        mutationFn: async (message: string) => {
            return await encryptMessage(message);
        },
        onSuccess: () => {
            void queryClient.invalidateQueries({ queryKey: MESSAGE_HISTORY_QUERY_KEY });
        },
        onError: (error) => {
            if (error instanceof ApiError && error.status === 401) {
                redirectToLogin();
            }
        },
    });

    const decryptMutation = useMutation({
        mutationFn: async (message: string) => {
            return await decryptMessage(message);
        },
        onError: (error) => {
            if (error instanceof ApiError && error.status === 401) {
                redirectToLogin();
            }
        },
    });

    const isSubmitting = encryptMutation.isPending || decryptMutation.isPending;

    const executeOperation = async (mode: MessageMode, text: string): Promise<string> => {
        const trimmed = text.trim();
        if (!trimmed) {
            throw new Error("Please provide a message.");
        }
        if (mode === "encrypt") {
            const res = await encryptMutation.mutateAsync(trimmed);
            return res.message;
        } else {
            const res = await decryptMutation.mutateAsync(trimmed);
            return res.message;
        }
    };

    return {
        executeOperation,
        isSubmitting,
        encryptMutation,
        decryptMutation,
    };
}
