# Continuous Integration

GitHub Actions runs the CI quality gates for pushes, pull requests, and manual
workflow dispatches. The workflow is defined in `.github/workflows/ci.yml`.
There is currently no continuous deployment: the workflow does not deploy the
application or push images to a registry.

Jenkins is not part of this project anymore. Qodana is also not wired into CI;
local `qodana.yaml` files are ignored unless the project intentionally adds that
tool later.

## Jobs

| Job | Purpose |
| --- | --- |
| `Gradle verification` | Run tests, Javadoc validation, and build the executable JAR with Java 21. |
| `Frontend verification` | Install locked npm dependencies, run focused frontend tests, and build the Vite React assets with Node.js 24. |
| `Container smoke test` | Build both application images, start the full development stack, and verify backend health, the Vite page, and authenticated API access through the Vite proxy. |

Gradle reports are uploaded as a workflow artifact and retained for seven days.
The container job runs after both verification jobs succeed.

## GitHub Configuration

No repository secrets are required. CI uses a fixed development-only encryption
key and database credentials for disposable containers.

The container job overrides:

| Variable | CI value | Reason |
| --- | --- | --- |
| `APP_PORT` | `18080` | Avoid conflicts with applications using port `8080`. |
| `FRONTEND_PORT` | `13000` | Avoid conflicts with applications using port `5173`. |
| `DB_PORT` | `15432` | Avoid conflicts with PostgreSQL using port `5432`. |
| `IMAGE_TAG` | `ci-<commit SHA>` | Identify the image built from a specific commit. |

After the workflow succeeds, configure the repository's default branch
protection to require `Gradle verification`, `Frontend verification`, and
`Container smoke test` before merging pull requests.

## Reproduce Locally

Create `.env` from `.env.example` before running the container commands.

Linux:

```bash
./gradlew --no-daemon clean test javadoc bootJar
cd frontend && npm ci && npm test && npm run build && cd ..
APP_PORT=18080 FRONTEND_PORT=13000 docker compose up -d --build --wait
curl --fail http://localhost:18080/actuator/health
curl --fail --location http://localhost:13000/
docker compose down
```

PowerShell:

```powershell
.\gradlew.bat --no-daemon clean test javadoc bootJar
Push-Location frontend
npm ci
npm test
npm run build
Pop-Location
$env:APP_PORT = "18080"
$env:FRONTEND_PORT = "13000"
docker compose up -d --build --wait
Invoke-RestMethod http://localhost:18080/actuator/health
Invoke-WebRequest http://localhost:13000/ -MaximumRedirection 5
docker compose down
Remove-Item Env:APP_PORT, Env:FRONTEND_PORT
```
