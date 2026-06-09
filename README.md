# Secure Message Application

Recruitment project for CSL Software.

Author: Paweł Ryfiak

## Overview

This project is a small full-stack application for encrypting, storing,
listing, and decrypting messages owned by authenticated users.

The backend is a Java 21 Spring Boot API. It uses Spring Security sessions,
CSRF protection, Spring Data JPA, Flyway, PostgreSQL, and AES-128-GCM message
encryption. The frontend is a simple React application served by Vite for local
development and proxied API calls.

The application is intentionally scoped as a local recruitment task. It does
not include registration, message sharing between users, production frontend
hosting, Jenkins, or deployment automation.

## Documentation

- [Setup](SETUP.md) - local prerequisites, environment variables, startup, and tests.
- [REST API](docs/REST_API.md) - endpoints, sessions, CSRF, validation, and errors.
- [Encryption](docs/ENCRYPTION.md) - AES-GCM format, key rules, and ownership checks.
- [Manual Testing](docs/MANUAL_TESTING.md) - PowerShell and curl smoke checks.
- [Containers](docs/CONTAINERS.md) - Docker Compose services and health checks.
- [CI/CD](docs/CI-CD.md) - GitHub Actions workflow and local reproduction.
- [HTTP Client Checks](http/README.md) - IntelliJ HTTP Client request files.

## Tech Stack

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA, Flyway.
- Database: PostgreSQL in Docker Compose, H2 for tests.
- Frontend: React, JavaScript, Vite, Anime.js, CSS.
- Infrastructure: Docker Compose and GitHub Actions.

## Quick Start

```text
Copy-Item .env.example .env
docker compose up -d --build --wait
```

Open:

```text
http://localhost:5173
```

Seeded users are documented in [SETUP.md](SETUP.md).

## Verification

```text
.\gradlew.bat --no-daemon test javadoc bootJar
Push-Location frontend
npm ci
npm test
npm run build
Pop-Location
```
