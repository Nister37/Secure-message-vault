# Setup

## Prerequisites

- Java 21
- Docker with Docker Compose

## Local Environment

Local runtime settings live in `.env`. The file is ignored by Git because it
contains local secrets.

Create it from the template:

PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux:

```bash
cp .env.example .env
```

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

## Start PostgreSQL

```text
docker compose up -d postgres
```

## Run Application

PowerShell:

```powershell
.\gradlew.bat bootRun
```

Linux:

```bash
./gradlew bootRun
```

Flyway runs database migrations on startup and seeds the local login users.

## Test

```powershell
.\gradlew.bat test
```
