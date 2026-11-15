import { z } from "zod";

export const MAX_MESSAGE_CHARACTERS = 10_000;
export const MAX_ENCRYPTED_MESSAGE_CHARACTERS = 54_000;

export const encryptMessageSchema = z.object({
    message: z
        .string()
        .min(1, "Message is required")
        .max(MAX_MESSAGE_CHARACTERS, `Message must not exceed ${MAX_MESSAGE_CHARACTERS} characters`),
});

export type EncryptMessageFormData = z.infer<typeof encryptMessageSchema>;

export const decryptMessageSchema = z.object({
    message: z
        .string()
        .min(1, "Encrypted message is required")
        .max(
            MAX_ENCRYPTED_MESSAGE_CHARACTERS,
            `Encrypted message must not exceed ${MAX_ENCRYPTED_MESSAGE_CHARACTERS} characters`
        ),
});

export type DecryptMessageFormData = z.infer<typeof decryptMessageSchema>;

export const messageFormSchema = z.object({
    message: z.string().min(1, "Message is required"),
});

export type MessageFormData = z.infer<typeof messageFormSchema>;

export const messageResponseSchema = z.object({
    message: z.string(),
});

export type MessageResponse = z.infer<typeof messageResponseSchema>;

export const messageHistoryItemSchema = z.object({
    id: z.string(),
    message: z.string(),
    createdAt: z.string(),
});

export type MessageHistoryItem = z.infer<typeof messageHistoryItemSchema>;

export const messageHistoryResponseSchema = z.object({
    messages: z.array(messageHistoryItemSchema),
    hasMore: z.boolean(),
});

export type MessageHistoryResponse = z.infer<typeof messageHistoryResponseSchema>;
