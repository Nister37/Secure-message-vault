import { useState } from "react";
import { copyText } from "../utils/clipboard";

export function useClipboard() {
    const [copied, setCopied] = useState(false);
    const [error, setError] = useState<string | null>(null);

    async function copy(text: string): Promise<boolean> {
        try {
            await copyText(text);
            setCopied(true);
            setError(null);
            setTimeout(() => setCopied(false), 2000);
            return true;
        } catch {
            setError("Unable to copy the result.");
            setCopied(false);
            return false;
        }
    }

    return { copied, error, copy };
}
