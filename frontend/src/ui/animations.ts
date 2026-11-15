import { animate } from "animejs/animation";

function prefersReducedMotion(): boolean {
    return (
        typeof window !== "undefined" &&
        window.matchMedia("(prefers-reduced-motion: reduce)").matches
    );
}

export function animateLoginEntrance(target: HTMLElement | null) {
    if (!target || prefersReducedMotion()) {
        return null;
    }

    return animate(target, {
        opacity: { from: 0.08 },
        translateY: { from: 36 },
        duration: 1000,
        ease: "out(2)",
    });
}

export function animateWorkspaceEntrance({
    operation,
    result,
    history,
}: {
    operation: HTMLElement | null;
    result: HTMLElement | null;
    history: HTMLElement | null;
}) {
    if (!operation || !result || !history || prefersReducedMotion()) {
        return [];
    }

    const sharedOptions = {
        opacity: { from: 0.08 },
        duration: 900,
        ease: "out(2)",
    };

    return [
        animate(operation, {
            ...sharedOptions,
            translateX: { from: -64 },
        }),
        animate(result, {
            ...sharedOptions,
            translateX: { from: 64 },
        }),
        animate(history, {
            ...sharedOptions,
            translateY: { from: 48 },
            delay: 120,
        }),
    ];
}

export function shake(target: HTMLElement | null) {
    if (!target || prefersReducedMotion()) {
        return null;
    }

    return animate(target, {
        keyframes: [
            { translateX: -6, duration: 45 },
            { translateX: 6, duration: 65 },
            { translateX: -4, duration: 55 },
            { translateX: 4, duration: 55 },
            { translateX: 0, duration: 45 },
        ],
        ease: "linear",
    });
}

export async function navigateWithTransition(
    path: string,
    { replace = false }: { replace?: boolean } = {}
): Promise<void> {
    const root = document.querySelector("#root");
    const supportsCrossDocumentTransitions =
        "onpageswap" in window && "onpagereveal" in window;

    if (root && !supportsCrossDocumentTransitions && !prefersReducedMotion()) {
        await animate(root, {
            opacity: 0,
            translateY: -8,
            duration: 160,
            ease: "in(2)",
        });
    }

    window.location[replace ? "replace" : "assign"](path);
}
