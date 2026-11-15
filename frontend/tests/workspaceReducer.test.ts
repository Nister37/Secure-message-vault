import assert from "node:assert/strict";
import test from "node:test";

import {
    initialWorkspaceState,
    workspaceReducer,
} from "../src/state/workspaceReducer.ts";
import type { WorkspaceState } from "../src/types/workspace.ts";

test("keeps separate input and result values for each mode", () => {
    let state = workspaceReducer(initialWorkspaceState, {
        type: "setInput",
        mode: "encrypt",
        input: "plain text",
    });
    state = workspaceReducer(state, {
        type: "setResult",
        mode: "encrypt",
        result: "encrypted text",
    });
    state = workspaceReducer(state, { type: "setMode", mode: "decrypt" });
    state = workspaceReducer(state, {
        type: "setInput",
        mode: "decrypt",
        input: "stored encrypted text",
    });

    assert.deepEqual(state.modes.encrypt, {
        input: "plain text",
        result: "encrypted text",
    });
    assert.deepEqual(state.modes.decrypt, {
        input: "stored encrypted text",
        result: "",
    });
});

test("reset clears only the selected mode", () => {
    const customState: WorkspaceState = {
        ...initialWorkspaceState,
        activeMode: "decrypt",
        modes: {
            encrypt: {
                input: "plain text",
                result: "encrypted text",
            },
            decrypt: {
                input: "stored encrypted text",
                result: "decrypted text",
            },
        },
    };

    const state = workspaceReducer(customState, { type: "resetMode" });

    assert.deepEqual(state.modes.encrypt, {
        input: "plain text",
        result: "encrypted text",
    });
    assert.deepEqual(state.modes.decrypt, {
        input: "",
        result: "",
    });
});
