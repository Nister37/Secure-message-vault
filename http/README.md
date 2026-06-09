# HTTP Client Checks

These files are manual smoke checks for IntelliJ IDEA's HTTP Client. They are
not a replacement for automated tests.

Use them when the local stack is running:

```text
docker compose up -d --build --wait
```

Run the CSRF token request before unsafe API requests (`POST`, `PUT`,
`PATCH`, `DELETE`). IntelliJ keeps the `XSRF-TOKEN` and `JSESSIONID` cookies
in its HTTP Client cookie jar. Use the token captured from `/api/csrf` with
the same cookie jar; creating a fresh session means fetching a fresh token.

