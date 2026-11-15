import type { ReactElement } from "react";
import { useAuth } from "../hooks/useAuth";
import { LoadingButton } from "./LoadingButton";

export function WorkspaceHeader(): ReactElement {
    const { username, logout, isLoggingOut } = useAuth();

    return (
        <header className="site-header">
            <div className="header-inner">
                <nav className="account-nav" aria-label="Account navigation">
                    <span className="account-name">
                        Signed in as <strong>{username ?? "authenticated user"}</strong>
                    </span>
                    <LoadingButton
                        className="button button-secondary button-small"
                        type="button"
                        loading={isLoggingOut}
                        loadingLabel="Logging out..."
                        onClick={() => logout()}
                    >
                        Log out
                    </LoadingButton>
                </nav>
            </div>
        </header>
    );
}
