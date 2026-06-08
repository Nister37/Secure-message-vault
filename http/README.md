# HTTP Client Checks

These files are manual smoke checks for IntelliJ IDEA's HTTP Client. They are
not a replacement for automated tests.

Use them when the local stack is running:

```text
docker compose up -d --build --wait
```

Run the login request before protected API requests. IntelliJ keeps the
`JSESSIONID` cookie in its HTTP Client cookie jar.

