# REST API

This API encrypts and decrypts messages through JSON endpoints.

## Runtime Setup

The application needs an AES key before it can encrypt or decrypt messages.
Set `APP_ENCRYPTION_KEY` to a Base64-encoded 16-byte AES key.

Example local-only key:

```text
AAECAwQFBgcICQoLDA0ODw==
```

Do not use this example key outside local development. If the real key changes,
messages encrypted with the old key cannot be decrypted anymore.

PowerShell:

```powershell
$env:APP_ENCRYPTION_KEY = "AAECAwQFBgcICQoLDA0ODw=="
.\gradlew.bat bootRun
```

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/messages/encrypt` | Encrypt a plaintext message. |
| `POST` | `/api/messages/decrypt` | Decrypt an encrypted message produced by this application. |

Both endpoints consume and produce `application/json`.

## Encrypt Message

```http
POST /api/messages/encrypt
Content-Type: application/json
Accept: application/json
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

Restrictions:

- `message` is required.
- `message` must not be blank.
- `message` must not exceed `10000` characters.

## Decrypt Message

```http
POST /api/messages/decrypt
Content-Type: application/json
Accept: application/json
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

- `message` is required.
- `message` must not be blank.
- `message` must not exceed `54000` characters.
- `message` must be an encrypted value produced by this application with the
  same encryption key.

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
| `400` | `VALIDATION_FAILED` | The request body is valid JSON, but a field is blank or too long. |
| `400` | `MALFORMED_REQUEST` | The request body is not valid JSON. |
| `415` | Spring default response | The request does not use `Content-Type: application/json`. |
| `406` | Spring default response | The client requests a response type other than JSON. |
| `422` | `DECRYPTION_FAILED` | The encrypted message is invalid, modified, or was encrypted with another key. |

The decryption error is intentionally generic. The API does not reveal whether
the key, IV, ciphertext, authentication tag, or Base64 input was wrong.

## Manual Testing With PowerShell

Start the application:

```powershell
$env:APP_ENCRYPTION_KEY = "AAECAwQFBgcICQoLDA0ODw=="
.\gradlew.bat bootRun
```

Encrypt a message:

```powershell
$encrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/encrypt" `
    -ContentType "application/json" `
    -Body '{"message":"REST example"}'

$encrypted.message
```

Decrypt the encrypted message:

```powershell
$decrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/decrypt" `
    -ContentType "application/json" `
    -Body (@{ message = $encrypted.message } | ConvertTo-Json)

$decrypted.message
```

Expected output:

```text
REST example
```

Test validation:

```powershell
Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/encrypt" `
    -ContentType "application/json" `
    -Body '{"message":" "}'
```

This should return `400 Bad Request` with code `VALIDATION_FAILED`.

Test invalid ciphertext:

```powershell
Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/decrypt" `
    -ContentType "application/json" `
    -Body '{"message":"invalid Base64!"}'
```

This should return `422 Unprocessable Content` with code `DECRYPTION_FAILED`.

## Manual Testing With Linux Curl

Start the application:

```bash
export APP_ENCRYPTION_KEY="AAECAwQFBgcICQoLDA0ODw=="
./gradlew bootRun
```

Encrypt a message:

```bash
curl --request POST "http://localhost:8080/api/messages/encrypt" \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"REST example"}'
```

Example response:

```json
{
  "message": "Base64 encrypted message"
}
```

Decrypt a message by replacing `<encrypted-message>` with the value returned by
the encrypt endpoint:

```bash
curl --request POST "http://localhost:8080/api/messages/decrypt" \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"<encrypted-message>"}'
```

Expected response:

```json
{
  "message": "REST example"
}
```

Test validation:

```bash
curl --request POST "http://localhost:8080/api/messages/encrypt" \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":" "}'
```

This should return `400 Bad Request` with code `VALIDATION_FAILED`.

Test invalid ciphertext:

```bash
curl --request POST "http://localhost:8080/api/messages/decrypt" \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --data '{"message":"invalid Base64!"}'
```

This should return `422 Unprocessable Content` with code `DECRYPTION_FAILED`.

## Automated Tests

Run the controller tests with:

```powershell
.\gradlew.bat test
```

The tests cover successful encryption/decryption, validation failures,
malformed JSON, oversized input, maximum Unicode plaintext, and invalid
ciphertext.
