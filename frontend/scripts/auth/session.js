const USERNAME_KEY = "secure-messages.username";

export function rememberUsername(username) {
    sessionStorage.setItem(USERNAME_KEY, username);
}

export function getRememberedUsername() {
    return sessionStorage.getItem(USERNAME_KEY);
}

export function clearSession() {
    sessionStorage.removeItem(USERNAME_KEY);
}

export function redirectToLogin() {
    clearSession();
    window.location.replace("login.html");
}
