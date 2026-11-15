import { useMutation, useQueryClient } from "@tanstack/react-query";
import { login as loginApi, logout as logoutApi } from "../api/authApi";
import {
    clearSession,
    getRememberedUsername,
    redirectToLogin,
    rememberUsername,
} from "../auth/session";
import type { AuthUser } from "../types/auth";
import { navigateWithTransition } from "../ui/animations";

export function useAuth() {
    const queryClient = useQueryClient();
    const rememberedUsername = getRememberedUsername();

    const loginMutation = useMutation({
        mutationFn: async ({ username, password }: { username: string; password: string }) => {
            return await loginApi(username, password);
        },
        onSuccess: async (user: AuthUser) => {
            rememberUsername(user.username);
            await navigateWithTransition("encryption.html");
        },
    });

    const logoutMutation = useMutation({
        mutationFn: async () => {
            await logoutApi();
        },
        onSettled: async () => {
            clearSession();
            queryClient.clear();
            await navigateWithTransition("login.html", { replace: true });
        },
    });

    return {
        username: rememberedUsername,
        isAuthenticated: Boolean(rememberedUsername),
        login: (credentials: { username: string; password: string }) =>
            loginMutation.mutateAsync(credentials),
        logout: () => logoutMutation.mutateAsync(),
        isLoggingIn: loginMutation.isPending,
        isLoggingOut: logoutMutation.isPending,
        loginError: loginMutation.error,
        redirectToLogin,
    };
}
