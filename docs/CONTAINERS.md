# Containers

The local container stack runs the frontend, backend application, and
PostgreSQL.

## Services

| Service | Purpose | Port |
| --- | --- | --- |
| `postgres` | PostgreSQL database | `${DB_PORT:-5432}` |
| `app` | Spring Boot backend API | `${APP_PORT:-8080}` |
| `frontend` | Vite React development server and `/api` proxy | `${FRONTEND_PORT:-5173}` |

## Build And Start

```text
docker compose up -d --build --wait
```

The `app` service waits for PostgreSQL to become healthy before starting.
The `frontend` service waits for the backend health check. Its source directory
is bind-mounted for live reload. Flyway runs migrations when the backend
starts.

## Health Checks

PostgreSQL uses `pg_isready`.

The backend exposes:

```text
GET /actuator/health
```

Verify manually:

```text
curl --fail http://localhost:8080/actuator/health
curl --fail --location http://localhost:5173/
```

The backend health response should be:

```json
{
  "status": "UP"
}
```

The frontend request should follow the root redirect and return the login page.

## Stop

```text
docker compose down
```

Remove the local database volume:

```text
docker compose down -v
```

## Images

The backend image is built with a Gradle builder stage and runs from a
distroless Java runtime as a non-root user.

The frontend image contains Node.js, npm dependencies, React, and Vite. It is
intended for local development rather than production deployment. Vite serves
the source files with live reload and forwards `/api` requests to the `app`
service, so browser requests remain same-origin. There is no nginx container
because this project currently has no production frontend runtime.
