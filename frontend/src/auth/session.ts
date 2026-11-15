const USERNAME_KEY = "secure-messages.username";

export function rememberUsername(username: string): void {
    sessionStorage.setItem(USERNAME_KEY, username);
}

export function getRememberedUsername(): string | null {
    return sessionStorage.getItem(USERNAME_KEY);
}

export function clearSession(): void {
    sessionStorage.removeItem(USERNAME_KEY);
}

export function redirectToLogin(): void {
    clearSession();
    window.location.replace("login.html");
}
