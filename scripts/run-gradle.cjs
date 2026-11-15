const { spawnSync } = require("node:child_process");
const isWin = process.platform === "win32";
const cmd = isWin ? "gradlew.bat" : "./gradlew";
const args = process.argv.slice(2);
const result = spawnSync(cmd, args, { stdio: "inherit", shell: true });
process.exit(result.status ?? 0);
