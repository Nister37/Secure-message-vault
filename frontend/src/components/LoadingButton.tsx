import { animate } from "animejs/animation";
import {
    type ButtonHTMLAttributes,
    type ReactElement,
    type ReactNode,
    useEffect,
    useRef,
} from "react";

export interface LoadingButtonProps
    extends ButtonHTMLAttributes<HTMLButtonElement> {
    children: ReactNode;
    loading?: boolean;
    loadingLabel?: string;
}

export function LoadingButton({
    children,
    className = "button",
    loading = false,
    loadingLabel,
    ...buttonProps
}: LoadingButtonProps): ReactElement {
    return (
        <button
            {...buttonProps}
            className={`${className} ${loading ? "button-loading" : ""}`}
            disabled={loading || buttonProps.disabled}
            aria-busy={loading}
        >
            {loading ? (
                <>
                    <LoadingSpinner />
                    <span>{loadingLabel}</span>
                </>
            ) : (
                children
            )}
        </button>
    );
}

function LoadingSpinner(): ReactElement {
    const spinnerRef = useRef<HTMLSpanElement>(null);

    useEffect(() => {
        if (!spinnerRef.current || window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
            return undefined;
        }

        const animation = animate(spinnerRef.current, {
            rotate: "1turn",
            duration: 700,
            ease: "linear",
            loop: true,
        });

        return () => {
            animation.revert();
        };
    }, []);

    return <span ref={spinnerRef} className="loading-spinner" aria-hidden="true" />;
}
