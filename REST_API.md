# REST API

This API is only for encrypting and decrypting the current user's own messages.
It is not a messaging platform between users. One user cannot send messages to
another user, read another user's encrypted values, or decrypt another user's
stored values.

Plaintext is encrypted before persistence. The database stores seeded users
with BCrypt password hashes, plus encrypted message text with the authenticated
owner's ID.

## Runtime Setup

The application needs an AES key and a PostgreSQL database.

Local runtime settings live in `.env`. The repository also contains
`.env.example` as the template. The local `.env` file is ignored by Git because
it contains runtime secrets.

Database settings:

| Environment variable | Default |
| --- | --- |
| `APP_ENCRYPTION_KEY` | Local `.env` example key |
| `DB_NAME` | `zadanie_rekrutacyjne` |
| `DB_PORT` | `5432` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/zadanie_rekrutacyjne` |
| `DB_USERNAME` | `zadanie_rekrutacyjne` |
| `DB_PASSWORD` | `zadanie_rekrutacyjne` |

`APP_ENCRYPTION_KEY` must contain a Base64-encoded 128-bit AES key:

```text
AAECAwQFBgcICQoLDA0ODw==
```

This example key is only for local development. If the real key changes,
messages encrypted with the old key cannot be decrypted anymore.

Flyway runs database migrations at startup and seeds the demo login users.

Start PostgreSQL with Docker Compose from the repository root:

PowerShell and Linux:

```text
docker compose up -d postgres
```

Stop PostgreSQL:

```text
docker compose down
```

Remove the local database volume and start fresh:

```text
docker compose down -v
```

PowerShell:

```powershell
.\gradlew.bat bootRun
```

Linux:

```bash
./gradlew bootRun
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

## Endpoints

| Method | Path | Authentication | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | Public | Start a session with seeded credentials. |
| `POST` | `/api/auth/logout` | Required | End the current session. |
| `POST` | `/api/messages/encrypt` | Required | Encrypt and store a message for the current user. |
| `POST` | `/api/messages/decrypt` | Required | Decrypt one of the current user's stored messages. |
| `GET` | `/api/messages` | Required | Return the current user's latest stored encrypted messages. |

All request and response bodies use `application/json`, except logout, which
returns `204 No Content`.

## Login

```http
POST /api/auth/login
Content-Type: application/json
Accept: application/json
```

Request body:

```json
{
  "username": "pawel",
  "password": "password123"
}
```

Successful response:

```json
{
  "username": "pawel"
}
```

Login state is stored in the server-side HTTP session. Clients must keep and
send the session cookie returned by login.

## Encrypt Message

```http
POST /api/messages/encrypt
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID=...
```

Request body:

```json
{
  "message": "Text to encrypt"
}
```

Response body:

```json
{
  "message": "Base64 encrypted message"
}
```

The encrypted message is saved in the database for the current user.

Restrictions:

- `message` is required
- `message` must not be blank
- `message` must not exceed `10000` characters

## Decrypt Message

```http
POST /api/messages/decrypt
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID=...
```

Request body:

```json
{
  "message": "Base64 encrypted message"
}
```

Response body:

```json
{
  "message": "Original plaintext message"
}
```

Restrictions:

- `message` is required
- `message` must not be blank
- `message` must not exceed `54000` characters
- `message` must be an encrypted value stored for the current user
- values stored for another user are rejected

## Message History

```http
GET /api/messages
Accept: application/json
Cookie: JSESSIONID=...
```

Response body:

```json
{
  "messages": [
    {
      "id": "message-uuid",
      "message": "Base64 encrypted message",
      "createdAt": "2026-06-08T12:00:00Z"
    }
  ]
}
```

The endpoint returns up to `20` latest encrypted messages for the current user.
It never returns another user's messages.

## Error Responses

Error responses use this JSON shape:

```json
{
  "code": "ERROR_CODE",
  "message": "Human-readable error message",
  "fieldErrors": {
    "fieldName": "Field error message"
  }
}
```

For non-validation errors, `fieldErrors` is empty.

| Status | Code | When it happens |
| --- | --- | --- |
| `400` | `VALIDATION_FAILED` | A JSON field is blank, malformed, or too long. |
| `400` | `MALFORMED_REQUEST` | The request body is not valid JSON. |
| `401` | `UNAUTHORIZED` | A protected endpoint is called without a valid session. |
| `401` | `INVALID_CREDENTIALS` | Login username or password is wrong. |
| `415` | Spring default response | The request does not use `Content-Type: application/json`. |
| `406` | Spring default response | The client requests a response type other than JSON. |
| `422` | `DECRYPTION_FAILED` | The encrypted message is invalid, modified, uses another key, or does not belong to the current user. |

The decryption error is intentionally generic. The API does not reveal whether
the key, IV, ciphertext, authentication tag, Base64 input, or ownership check
was wrong.

## Manual Testing With PowerShell

PowerShell session handling is the important part of this test. Login stores
the returned `JSESSIONID` cookie with `-SessionVariable session`. Every
protected request must then pass that same cookie with `-WebSession $session`.

Check that protected endpoints reject unauthenticated requests:

```powershell
try {
    Invoke-WebRequest `
        -Method Get `
        -Uri "http://localhost:8080/api/messages"
} catch {
    $_.Exception.Response.StatusCode.value__
    $_.ErrorDetails.Message
}
```

Expected status:

```text
401
```

Login and keep the session:

```powershell
$loginResponse = Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/login" `
    -ContentType "application/json" `
    -SessionVariable session `
    -Body '{"username":"pawel","password":"password123"}'

$loginResponse.StatusCode
$loginResponse.Content
$session.Cookies.GetCookies("http://localhost:8080")
```

Encrypt a message:

```powershell
$encrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/encrypt" `
    -ContentType "application/json" `
    -WebSession $session `
    -Body '{"message":"REST example"}'

$encrypted.message
```

Read history:

```powershell
Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/messages" `
    -WebSession $session
```

Decrypt the encrypted message:

```powershell
$decrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/decrypt" `
    -ContentType "application/json" `
    -WebSession $session `
    -Body (@{ message = $encrypted.message } | ConvertTo-Json)

$decrypted.message
```

Expected output:

```text
REST example
```

Verify owner isolation by logging in as `tomasz` with a separate session:

```powershell
Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/login" `
    -ContentType "application/json" `
    -SessionVariable tomaszSession `
    -Body '{"username":"tomasz","password":"password123"}'

Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/messages" `
    -WebSession $tomaszSession
```

Tomasz's history should not contain Pawel's encrypted message.

Trying to decrypt Pawel's encrypted message as Tomasz should fail:

```powershell
try {
    Invoke-WebRequest `
        -Method Post `
        -Uri "http://localhost:8080/api/messages/decrypt" `
        -ContentType "application/json" `
        -WebSession $tomaszSession `
        -Body (@{ message = $encrypted.message } | ConvertTo-Json)
} catch {
    $_.Exception.Response.StatusCode.value__
    $_.ErrorDetails.Message
}
```

Expected status:

```text
422
```

Logout:

```powershell
Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/logout" `
    -WebSession $session
```

After logout, Pawel's old session should no longer access protected endpoints:

```powershell
try {
    Invoke-WebRequest `
        -Method Get `
        -Uri "http://localhost:8080/api/messages" `
        -WebSession $session
} catch {
    $_.Exception.Response.StatusCode.value__
    $_.ErrorDetails.Message
}
```

Expected status:

```text
401
```

## Manual Testing With Linux Curl

Check that protected endpoints reject unauthenticated requests:

```bash
curl --include --request GET "http://localhost:8080/api/messages"
```

Expected status:

```text
HTTP/1.1 401
```

Login and store cookies:

```bash
curl --request POST "http://localhost:8080/api/auth/login" \
  --cookie-jar pawel-cookies.txt \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"username":"pawel","password":"password123"}'
```

Encrypt a message:

```bash
curl --request POST "http://localhost:8080/api/messages/encrypt" \
  --cookie-jar pawel-cookies.txt \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"REST example"}'
```

Read history:

```bash
curl --request GET "http://localhost:8080/api/messages" \
  --cookie pawel-cookies.txt \
  --header "Accept: application/json"
```

Decrypt a message by replacing `<encrypted-message>` with a value returned by
encrypt or history:

```bash
curl --request POST "http://localhost:8080/api/messages/decrypt" \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"<encrypted-message>"}'
```

Verify owner isolation by logging in as `tomasz` with a separate cookie jar:

```bash
curl --request POST "http://localhost:8080/api/auth/login" \
  --cookie-jar tomasz-cookies.txt \
  --cookie tomasz-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"username":"tomasz","password":"password123"}'

curl --request GET "http://localhost:8080/api/messages" \
  --cookie tomasz-cookies.txt \
  --header "Accept: application/json"
```

Tomasz's history should not contain Pawel's encrypted message.

Trying to decrypt Pawel's encrypted message as Tomasz should fail:

```bash
curl --include --request POST "http://localhost:8080/api/messages/decrypt" \
  --cookie tomasz-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"<encrypted-message>"}'
```

Expected status:

```text
HTTP/1.1 422
```

Logout:

```bash
curl --request POST "http://localhost:8080/api/auth/logout" \
  --cookie pawel-cookies.txt
```

After logout, Pawel's old cookie jar should no longer access protected endpoints:

```bash
curl --include --request GET "http://localhost:8080/api/messages" \
  --cookie pawel-cookies.txt
```

Expected status:

```text
HTTP/1.1 401
```

## Automated Tests

Run tests with:

```powershell
.\gradlew.bat test
```

Tests use an in-memory H2 database in PostgreSQL compatibility mode. They cover
encryption/decryption, validation failures, malformed JSON, runtime key
validation, login, unauthenticated access, persistence, history, and
owner-scoped decryption/history.
