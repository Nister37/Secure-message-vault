import { animate } from "animejs/animation";
import { useEffect, useRef } from "react";

export function LoadingButton({
    children,
    className = "button",
    loading,
    loadingLabel,
    ...buttonProps
}) {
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
            ) : children}
        </button>
    );
}

function LoadingSpinner() {
    const spinnerRef = useRef(null);

    useEffect(() => {
        if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
            return undefined;
        }

        const animation = animate(spinnerRef.current, {
            rotate: "1turn",
            duration: 700,
            ease: "linear",
            loop: true,
        });

        return () => animation.revert();
    }, []);

    return <span ref={spinnerRef} className="loading-spinner" aria-hidden="true" />;
}
