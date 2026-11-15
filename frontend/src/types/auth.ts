import { z } from "zod";

export const loginSchema = z.object({
    username: z
        .string()
        .trim()
        .min(1, "Username is required")
        .max(64, "Username must not exceed 64 characters"),
    password: z
        .string()
        .min(1, "Password is required")
        .max(128, "Password must not exceed 128 characters"),
});

export type LoginFormData = z.infer<typeof loginSchema>;

export const authUserSchema = z.object({
    username: z.string(),
});

export type AuthUser = z.infer<typeof authUserSchema>;

export const csrfTokenResponseSchema = z.object({
    headerName: z.string(),
    token: z.string(),
});

export type CsrfTokenResponse = z.infer<typeof csrfTokenResponseSchema>;
