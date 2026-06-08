# Continuous Integration

GitHub Actions runs the CI quality gates for pushes, pull requests, and manual
workflow dispatches. The workflow is defined in `.github/workflows/ci.yml`.
There is currently no continuous deployment: the workflow does not deploy the
application or push images to a registry.

## Jobs

| Job | Purpose |
| --- | --- |
| `Gradle verification` | Run tests, Javadoc validation, and build the executable JAR with Java 21. |
| `Container smoke test` | Build the backend image, start PostgreSQL and the backend, and verify `/actuator/health`. |

Gradle reports are uploaded as a workflow artifact and retained for seven days.
The container job runs after Gradle verification succeeds.

## GitHub Configuration

No repository secrets are required. CI uses a fixed development-only encryption
key and database credentials for disposable containers.

The container job overrides:

| Variable | CI value | Reason |
| --- | --- | --- |
| `APP_PORT` | `18080` | Avoid conflicts with applications using port `8080`. |
| `DB_PORT` | `15432` | Avoid conflicts with PostgreSQL using port `5432`. |
| `IMAGE_TAG` | `ci-<commit SHA>` | Identify the image built from a specific commit. |

After the workflow succeeds, configure the repository's default branch
protection to require `Gradle verification` and `Container smoke test` before
merging pull requests.

## Reproduce Locally

Create `.env` from `.env.example` before running the container commands.

Linux:

```bash
./gradlew --no-daemon clean test javadoc bootJar
APP_PORT=18080 docker compose up -d --build --wait
curl --fail http://localhost:18080/actuator/health
docker compose down
```

PowerShell:

```powershell
.\gradlew.bat --no-daemon clean test javadoc bootJar
$env:APP_PORT = "18080"
docker compose up -d --build --wait
Invoke-RestMethod http://localhost:18080/actuator/health
docker compose down
Remove-Item Env:APP_PORT
```
