# Setup

## Prerequisites

- Java 21
- Docker with Docker Compose

## Runtime Configuration

The application needs an AES key and a PostgreSQL database.

Local runtime settings live in `.env`. The repository also contains
`.env.example` as the template. The local `.env` file is ignored by Git because
it contains runtime secrets.

Create it from the template:

PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux:

```bash
cp .env.example .env
```

Database settings:

| Environment variable | Default |
| --- | --- |
| `APP_ENCRYPTION_KEY` | Local `.env` example key |
| `DB_NAME` | `zadanie_rekrutacyjne` |
| `DB_PORT` | `5432` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/zadanie_rekrutacyjne` |
| `DB_USERNAME` | `zadanie_rekrutacyjne` |
| `DB_PASSWORD` | `zadanie_rekrutacyjne` |

## Generate Encryption Key

`APP_ENCRYPTION_KEY` must contain a Base64-encoded 128-bit AES key.

PowerShell:

```powershell
$key = New-Object byte[] 16
[System.Security.Cryptography.RandomNumberGenerator]::Fill($key)
[Convert]::ToBase64String($key)
```

Linux:

```bash
openssl rand -base64 16
```

Put the generated value in `.env`:

```text
APP_ENCRYPTION_KEY=PASTE_GENERATED_VALUE_HERE
```

Keep the same key for the same database. If the key changes, old encrypted
messages cannot be decrypted anymore. For a local reset, remove the database
volume and start PostgreSQL again:

```text
docker compose down -v
docker compose up -d postgres
```

## Seeded Users

There is no registration endpoint. Login uses credentials seeded into the
database by Flyway:

| Username | Password |
| --- | --- |
| `pawel` | `password123` |
| `tomasz` | `password123` |

Each user has a stable database ID. That owner ID is stored with encrypted
messages and used for history/decryption checks.

## Start PostgreSQL Only

```text
docker compose up -d postgres
```

## Run Application Locally

PowerShell:

```powershell
.\gradlew.bat bootRun
```

Linux:

```bash
./gradlew bootRun
```

Flyway runs database migrations on startup and seeds the local login users.

## Run Full App Stack

Build and start the backend container plus PostgreSQL:

```text
docker compose up -d --build --wait
```

If local port `8080` is already in use, change `APP_PORT` in `.env` before
starting the stack.

Check the container health endpoint:

```text
curl --fail http://localhost:8080/actuator/health
```

Stop the stack:

```text
docker compose down
```

## Test

PowerShell:

```powershell
.\gradlew.bat test
```

Linux:

```bash
./gradlew test
```
