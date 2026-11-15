import { createServer } from "vite";
import { chromium } from "playwright";
import assert from "node:assert";

async function runSmokeTest() {
    console.log("Starting Vite dev server for Playwright verification...");
    const server = await createServer({
        configFile: "./vite.config.ts",
        server: { port: 5199 },
    });
    await server.listen();
    const baseUrl = `http://localhost:5199`;
    console.log(`Vite test server listening on ${baseUrl}`);

    console.log("Launching headless Chromium browser...");
    const browser = await chromium.launch({ headless: true });
    const page = await browser.newPage();

    const pageErrors = [];
    page.on("console", (msg) => {
        if (msg.type() === "error") {
            pageErrors.push(`[Console Error] ${msg.text()}`);
        }
    });
    page.on("pageerror", (err) => {
        if (!err.message.includes("ViewTransition opt-in disabled")) {
            pageErrors.push(`[Page Error] ${err.message}`);
        }
    });

    try {
        console.log("Checking root redirect to login.html...");
        await page.goto(`${baseUrl}/`);
        assert(page.url().includes("login.html"), `Expected redirect to login.html, got ${page.url()}`);

        console.log("Checking login page elements and heading...");
        await page.waitForSelector("#login-title");
        const loginTitle = await page.textContent("#login-title");
        assert.strictEqual(loginTitle, "Sign in to your account");

        console.log("Checking client validation on empty form submission...");
        await page.click("button[type=submit]");
        await page.waitForSelector(".feedback", { timeout: 3000 });
        const feedback = await page.textContent(".feedback");
        assert(
            feedback.includes("Username is required") || feedback.includes("Password is required"),
            `Unexpected validation feedback: ${feedback}`
        );

        console.log("Checking unauthenticated redirect when accessing encryption.html directly...");
        await page.goto(`${baseUrl}/encryption.html`);
        await page.waitForTimeout(500);
        assert(
            page.url().includes("login.html"),
            `Expected redirect to login.html when accessing workspace without session, got ${page.url()}`
        );

        console.log("Checking workspace page rendering with authenticated session...");
        const authContext = await browser.newContext();
        const authPage = await authContext.newPage();
        await authPage.addInitScript(() => {
            sessionStorage.setItem("secure-messages.username", "pawel");
        });
        await authPage.route("**/api/messages**", async (route) => {
            await route.fulfill({
                status: 200,
                contentType: "application/json",
                body: JSON.stringify({ messages: [], hasMore: false }),
            });
        });
        await authPage.goto(`${baseUrl}/encryption.html`);
        await authPage.waitForSelector("#workspace-title");
        const wsTitle = await authPage.textContent("#workspace-title");
        assert.strictEqual(wsTitle, "Encrypt and decrypt securely");

        const operationTitle = await authPage.textContent("#operation-title");
        assert.strictEqual(operationTitle, "Encrypt a message");

        const modeDecryptTab = await authPage.locator('button[role="tab"]:has-text("Decrypt")');
        await modeDecryptTab.click();
        await authPage.waitForTimeout(200);
        const decryptTitle = await authPage.textContent("#operation-title");
        assert.strictEqual(decryptTitle, "Decrypt a message");

        assert.strictEqual(pageErrors.length, 0, `Page errors detected: ${pageErrors.join(", ")}`);
        console.log("Playwright browser smoke tests completed with 0 errors!");
    } finally {
        await browser.close();
        await server.close();
    }
}

runSmokeTest().catch((err) => {
    console.error("Playwright smoke test failed:", err);
    process.exit(1);
});
