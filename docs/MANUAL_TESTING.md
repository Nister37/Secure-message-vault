# Manual Testing

Use this guide after completing [SETUP.md](../SETUP.md). The examples assume the
application is running on `http://localhost:8080`.

## Test Matrix

| Check | Expected result |
| --- | --- |
| Protected endpoint without login | `401 UNAUTHORIZED` |
| Login with seeded user | `200 OK` and `JSESSIONID` cookie |
| Encrypt message | `200 OK`, encrypted text differs from plaintext |
| Read history | current user's encrypted messages only |
| Decrypt own message | original plaintext |
| Other user history | does not include first user's messages |
| Other user decrypt | `422 DECRYPTION_FAILED` |
| Unsafe request without CSRF token | `403 FORBIDDEN` |
| Logout | `204 No Content` |
| Old session after logout | `401 UNAUTHORIZED` |

## PowerShell

PowerShell session handling is the key detail. Fetch the CSRF token first; that
creates the cookie jar used by later login and message requests.

```powershell
$csrf = Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/csrf" `
    -SessionVariable session

$csrfHeaders = @{ ($csrf.headerName) = $csrf.token }
```

Every unsafe request (`POST`, `PUT`, `PATCH`, `DELETE`) must send
`-Headers $csrfHeaders`. Every protected request must pass the same cookie jar
with `-WebSession $session`.

### 1. Reject Unauthenticated Access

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

### 2. Login And Keep Session

```powershell
$loginResponse = Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/login" `
    -ContentType "application/json" `
    -Headers $csrfHeaders `
    -WebSession $session `
    -Body '{"username":"pawel","password":"password123"}'

$loginResponse.StatusCode
$loginResponse.Content
$session.Cookies.GetCookies("http://localhost:8080")
```

Expected:

```text
200
```

The cookie list should include `JSESSIONID`.

### 3. Encrypt Message

```powershell
$encrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/encrypt" `
    -ContentType "application/json" `
    -Headers $csrfHeaders `
    -WebSession $session `
    -Body '{"message":"REST example"}'

$encrypted.message
```

Expected: a Base64-looking encrypted value, not `REST example`.

### 4. Read History

```powershell
Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/messages" `
    -WebSession $session
```

Expected: the encrypted value appears in Pawel's history.

### 5. Decrypt Own Message

```powershell
$decrypted = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/messages/decrypt" `
    -ContentType "application/json" `
    -Headers $csrfHeaders `
    -WebSession $session `
    -Body (@{ message = $encrypted.message } | ConvertTo-Json)

$decrypted.message
```

Expected output:

```text
REST example
```

### 6. Verify Owner Isolation

Log in as Tomasz with a separate session:

```powershell
$tomaszCsrf = Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/csrf" `
    -SessionVariable tomaszSession

$tomaszCsrfHeaders = @{ ($tomaszCsrf.headerName) = $tomaszCsrf.token }

Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/login" `
    -ContentType "application/json" `
    -Headers $tomaszCsrfHeaders `
    -WebSession $tomaszSession `
    -Body '{"username":"tomasz","password":"password123"}'

Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/api/messages" `
    -WebSession $tomaszSession
```

Expected: Tomasz's history does not contain Pawel's encrypted message.

Trying to decrypt Pawel's encrypted message as Tomasz should fail:

```powershell
try {
    Invoke-WebRequest `
        -Method Post `
        -Uri "http://localhost:8080/api/messages/decrypt" `
        -ContentType "application/json" `
        -Headers $tomaszCsrfHeaders `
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

### 7. Logout

```powershell
Invoke-WebRequest `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/logout" `
    -Headers $csrfHeaders `
    -WebSession $session
```

Expected status:

```text
204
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

## Linux Curl

### 1. Reject Unauthenticated Access

```bash
curl --include --request GET "http://localhost:8080/api/messages"
```

Expected status:

```text
HTTP/1.1 401
```

### 2. Login And Store Cookies

```bash
curl --silent --show-error \
  --cookie-jar pawel-cookies.txt \
  --cookie pawel-cookies.txt \
  "http://localhost:8080/api/csrf" > pawel-csrf.json

CSRF_TOKEN=$(python3 -c "import json; print(json.load(open('pawel-csrf.json'))['token'])")

curl --request POST "http://localhost:8080/api/auth/login" \
  --cookie-jar pawel-cookies.txt \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --header "X-XSRF-TOKEN: ${CSRF_TOKEN}" \
  --data '{"username":"pawel","password":"password123"}'
```

Expected: JSON body with `"username":"pawel"` and a `JSESSIONID` in
`pawel-cookies.txt`.

### 3. Encrypt Message

```bash
curl --request POST "http://localhost:8080/api/messages/encrypt" \
  --cookie-jar pawel-cookies.txt \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --header "X-XSRF-TOKEN: ${CSRF_TOKEN}" \
  --data '{"message":"REST example"}'
```

### 4. Read History

```bash
curl --request GET "http://localhost:8080/api/messages" \
  --cookie pawel-cookies.txt \
  --header "Accept: application/json"
```

### 5. Decrypt Own Message

Replace `<encrypted-message>` with a value returned by encrypt or history:

```bash
curl --request POST "http://localhost:8080/api/messages/decrypt" \
  --cookie pawel-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --header "X-XSRF-TOKEN: ${CSRF_TOKEN}" \
  --data '{"message":"<encrypted-message>"}'
```

Expected response:

```json
{
  "message": "REST example"
}
```

### 6. Verify Owner Isolation

Log in as Tomasz with a separate cookie jar:

```bash
curl --silent --show-error \
  --cookie-jar tomasz-cookies.txt \
  --cookie tomasz-cookies.txt \
  "http://localhost:8080/api/csrf" > tomasz-csrf.json

TOMASZ_CSRF_TOKEN=$(python3 -c "import json; print(json.load(open('tomasz-csrf.json'))['token'])")

curl --request POST "http://localhost:8080/api/auth/login" \
  --cookie-jar tomasz-cookies.txt \
  --cookie tomasz-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --header "X-XSRF-TOKEN: ${TOMASZ_CSRF_TOKEN}" \
  --data '{"username":"tomasz","password":"password123"}'

curl --request GET "http://localhost:8080/api/messages" \
  --cookie tomasz-cookies.txt \
  --header "Accept: application/json"
```

Expected: Tomasz's history does not contain Pawel's encrypted message.

Trying to decrypt Pawel's encrypted message as Tomasz should fail:

```bash
curl --include --request POST "http://localhost:8080/api/messages/decrypt" \
  --cookie tomasz-cookies.txt \
  --header "Content-Type: application/json" \
  --header "Accept: application/json" \
  --header "X-XSRF-TOKEN: ${TOMASZ_CSRF_TOKEN}" \
  --data '{"message":"<encrypted-message>"}'
```

Expected status:

```text
HTTP/1.1 422
```

### 7. Logout

```bash
curl --request POST "http://localhost:8080/api/auth/logout" \
  --cookie pawel-cookies.txt \
  --header "X-XSRF-TOKEN: ${CSRF_TOKEN}"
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
