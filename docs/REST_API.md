# REST API

This API encrypts and decrypts the current user's own messages. It is not a
messaging platform between users. One user cannot send messages to another user,
read another user's encrypted values, or decrypt another user's stored values.

Plaintext is encrypted before persistence. The database stores seeded users
with BCrypt password hashes, plus encrypted message text with the authenticated
owner's ID.

Setup instructions are in [SETUP.md](../SETUP.md). Manual API checks are in
[MANUAL_TESTING.md](MANUAL_TESTING.md) and the IntelliJ HTTP Client files under
[`http/`](../http/).

## Endpoints

| Method | Path | Authentication | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/csrf` | Public | Return the CSRF header name and token for unsafe requests. |
| `POST` | `/api/auth/login` | Public | Start a session with seeded credentials. |
| `POST` | `/api/auth/logout` | Required | End the current session. |
| `POST` | `/api/messages/encrypt` | Required | Encrypt and store a message for the current user. |
| `POST` | `/api/messages/decrypt` | Required | Decrypt one of the current user's stored messages. |
| `GET` | `/api/messages?page=0` | Required | Return the current user's stored encrypted messages in pages of 10. |

All request and response bodies use `application/json`, except logout, which
returns `204 No Content`.

## CSRF

CSRF protection is enabled for unsafe HTTP methods such as `POST`. Public
login means no existing authenticated session is required; it does not mean the
login request is CSRF-exempt.

Manual clients must first call:

```http
GET /api/csrf
Accept: application/json
```

Response body:

```json
{
  "headerName": "X-XSRF-TOKEN",
  "token": "csrf-token-value"
}
```

Send the returned token in the named header on every unsafe request, together
with the cookies from the same client session.

## Login

```http
POST /api/auth/login
Content-Type: application/json
Accept: application/json
X-XSRF-TOKEN: csrf-token-value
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
X-XSRF-TOKEN: csrf-token-value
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
X-XSRF-TOKEN: csrf-token-value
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
GET /api/messages?page=0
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
  ],
  "hasMore": false
}
```

The endpoint returns up to `10` encrypted messages for the current user, newest
first. Increase the zero-based `page` parameter while `hasMore` is `true`.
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
| `403` | `FORBIDDEN` | CSRF token is missing/invalid, or an authenticated request is denied. |
| `415` | Spring default response | The request does not use `Content-Type: application/json`. |
| `406` | Spring default response | The client requests a response type other than JSON. |
| `422` | `DECRYPTION_FAILED` | The encrypted message is invalid, modified, uses another key, or does not belong to the current user. |

The decryption error is intentionally generic. The API does not reveal whether
the key, IV, ciphertext, authentication tag, Base64 input, or ownership check
was wrong.
