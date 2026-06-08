# Containers

The local container stack runs the backend application and PostgreSQL.

## Services

| Service | Purpose | Port |
| --- | --- | --- |
| `postgres` | PostgreSQL database | `${DB_PORT:-5432}` |
| `app` | Spring Boot backend API | `${APP_PORT:-8080}` |

## Build And Start

```text
docker compose up -d --build --wait
```

The `app` service waits for PostgreSQL to become healthy before starting.
Flyway runs migrations when the backend starts.

## Health Checks

PostgreSQL uses `pg_isready`.

The backend exposes:

```text
GET /actuator/health
```

Verify manually:

```text
curl --fail http://localhost:8080/actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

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
