const MODES = ["encrypt", "decrypt"];

function emptyModeState() {
    return {
        input: "",
        result: "",
    };
}

export function createWorkspaceState() {
    let activeMode = "encrypt";
    const modes = {
        encrypt: emptyModeState(),
        decrypt: emptyModeState(),
    };

    function assertMode(mode) {
        if (!MODES.includes(mode)) {
            throw new Error(`Unsupported workspace mode: ${mode}`);
        }
    }

    return {
        getActiveMode() {
            return activeMode;
        },
        getMode(mode = activeMode) {
            assertMode(mode);
            return { ...modes[mode] };
        },
        setActiveMode(mode) {
            assertMode(mode);
            activeMode = mode;
        },
        setInput(value, mode = activeMode) {
            assertMode(mode);
            modes[mode].input = value;
        },
        setResult(value, mode = activeMode) {
            assertMode(mode);
            modes[mode].result = value;
        },
        reset(mode = activeMode) {
            assertMode(mode);
            modes[mode] = emptyModeState();
        },
    };
}
