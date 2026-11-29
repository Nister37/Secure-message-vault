# Secure Messages Monorepo

## Demonstration

[![Watch the Secure Message Vault walkthrough](docs/demo/secure-message-vault-demo-v3-thumbnail.png)](docs/demo/secure-message-vault-demo-v3.mp4)

[Watch the 1:44 demo](docs/demo/secure-message-vault-demo-v3.mp4) · [English captions](docs/demo/secure-message-vault-demo-v3.vtt)

Create a private note, recover it from the owner's session, and see a second account denied. The walkthrough covers input validation, server-side encryption, and the boundary between the React client and the Spring Boot use cases.

> Authenticated message encryption and decryption vault powered by Spring Boot 4, React 19, TypeScript, and Hexagonal Architecture.

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.0.6-brightgreen" alt="Spring Boot 4.0.6" />
  <img src="https://img.shields.io/badge/React-19.2.7-blue" alt="React 19" />
  <img src="https://img.shields.io/badge/TypeScript-7.0.2-blue" alt="TypeScript" />
  <img src="https://img.shields.io/badge/TanStack_Query-5-red" alt="TanStack Query" />
  <img src="https://img.shields.io/badge/Nx-Monorepo-black" alt="Nx Monorepo" />
  <img src="https://img.shields.io/badge/PostgreSQL-16-blue" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED" alt="Docker Compose" />
</p>

---

## Overview

Think of Secure Messages as a digital locked diary. When you write a private note:

1. **Scrambled on Arrival**: The system takes your words and scrambles them into unreadable ciphertext using AES-128-GCM before saving them into the PostgreSQL database.
2. **Safe at Rest**: Even if an unauthorized intruder inspects the database tables directly, they only see random-looking strings.
3. **Owner-Exclusive Keys**: When you want to read your secret notes again, the backend checks that you are signed in, confirms that you created the note, and only then decrypts it back into readable text for you.
4. **Isolated & Robust**: Built using clean Hexagonal Architecture (Ports and Adapters) with zero leakage of framework details into pure domain aggregates.

---

## Architecture Highlights

- **Hexagonal Architecture (Ports & Adapters - Programming 6 Taxonomy)**:
  - **Inbound Adapters (`adapter/in/`)**: `MessageController`, `EncryptMessageRequest`, `DecryptMessageRequest`, `MessageResponse`, `MessageApiMapper` (REST), and `EncryptionConsoleRunner`, `EncryptionConsoleView` (Console).
  - **Outbound Adapters (`adapter/out/`)**: `PostgresMessagePersistenceAdapter`, `EncryptedMessageRepository`, `EncryptedMessageJpaEntity` (PostgreSQL persistence) and `AesGcmCipherAdapter`, `AesGcmMessageCipher` (AES-128-GCM cryptography).
  - **Core Application Services (`core/`)**: `DefaultEncryptMessageUseCase`, `DefaultDecryptMessageUseCase`, `DefaultListUserMessagesUseCase`, and composite `MessageService`.
  - **Domain Model (`domain/`)**: Pure `EncryptedMessage` aggregate root isolated from JPA annotations under `domain/aggregate/`, with designated `domain/vo/` and `domain/enums/` modules.
  - **Ports (`port/`)**: Inbound use cases (`port/in/usecase/`), domain commands (`port/in/command/`), and outbound persistence/crypto ports (`port/out/`).
  - **Top-Level Infrastructure & Shared Kernel**: `config/` (`SecurityConfiguration`, `GlobalExceptionHandler`, `OpenApiConfiguration`) and `common/` (`UserId`, `DomainException`, `SliceResponse`).
- **Shared Kernel & Tactical DDD**:
  - Strongly typed `UserId` value object eliminating primitive obsession.
  - Decoupled `SliceResponse<T>` pagination contract free from Spring Data web coupling.
  - Abstract `DomainException` unifying API error reporting under RFC 7807 standards.
- **Open Host Service (OHS) & Published Language (PL)**:
  - OpenAPI 3.0 / Swagger UI documentation served live at `/swagger-ui.html` and `/api/docs`.
  - Strict Jakarta validation constraints on DTO records synchronized with frontend TypeScript types and Zod schemas.
- **Anti-Corruption Layer (ACL)**:
  - MapStruct mapper (`MessageApiMapper`) strictly maps external DTOs into domain commands and response contracts.
  - Outbound cryptographic adapter translates cipher exceptions into clean domain exceptions without leakage.
- **Testing Architecture & Patterns**:
  - Declarative security mocking via `@WithMockCustomUser` eliminating manual security context setup.
  - Test slices with `@WebMvcTest(MessageController.class)` and `@AutoConfigureMockMvc`.
  - Object Mother pattern via `TestHelper` centralizing test entity, principal, and command creation.
  - Enriched HTTP request integration scripts in `http/` with `client.assert(...)`.
  - Automated Playwright browser smoke test suite verifying zero 4xx/5xx errors on DOM navigation and redirects.
- **Modern TypeScript Frontend**:
  - Strict TypeScript migration with zero JavaScript files remaining.
  - State and server cache synchronization managed by TanStack Query (`@tanstack/react-query`).
  - Modular hooks (`useAuth`, `useMessageOperations`, `useMessageHistory`, `useClipboard`).
  - Declarative forms with `react-hook-form` and `zodResolver`.

---

## Tech Stack

| Layer | Technologies |
|---|---|
| **Backend Framework** | Java 21, Spring Boot 4.0.6, Spring Security 7, Spring Data JPA, Flyway |
| **Backend Architecture** | Hexagonal Architecture (Ports & Adapters), MapStruct, SpringDoc OpenAPI 3.2.0 |
| **Database** | PostgreSQL 16 (production and compose), H2 (in-memory testing) |
| **Frontend Framework** | React 19.2.7, TypeScript 7.0.2, Vite 8.0.16 |
| **Frontend State & Data** | TanStack Query 5 (React Query), Anime.js 4.4.1 |
| **Monorepo Tooling** | Nx 23, Node.js 20+ |
| **Testing** | JUnit 5, AssertJ, Mockito, Spring WebMvcTest slice, Node test runner |
| **Infrastructure** | Docker Compose, GitHub Actions CI |

---

## Quickstart (Docker Compose)

The fastest way to spin up the entire application stack (PostgreSQL database, Flyway schema migrations, Spring Boot API, and Vite web client) is with Docker Compose:

### 1. Prerequisites
- Docker Engine 24+ and Docker Compose v2+
- Git

### 2. Launch
```bash
# 1. Clone repository
git clone https://github.com/Nister37/zadanie-rekrutacyjne-csl-software.git
cd zadanie-rekrutacyjne-csl-software

# 2. Configure environment
cp .env.example .env

# 3. Start services
docker compose up -d --build --wait
```

### 3. Service Endpoints
- **Web Interface**: [http://localhost:5173](http://localhost:5173)
- **Backend API**: [http://localhost:8080](http://localhost:8080)
- **API Health Check**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- **Interactive Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI Schema**: [http://localhost:8080/api/docs](http://localhost:8080/api/docs)

### 4. Seeded Accounts
| Username | Password | Role |
|---|---|---|
| `pawel` | `password123` | USER |
| `tomasz` | `password123` | USER |

---

## Local Host Development

If you prefer running services directly on your host machine:

### 1. Prerequisites
- Java 21 JDK (Eclipse Temurin or OpenJDK)
- Node.js 20+ and npm 10+
- Running PostgreSQL instance (or use `docker compose up db -d`)

### 2. Configure Environment
```bash
# Copy default settings
cp .env.example .env
```

### 3. Install Dependencies
```bash
# Install root monorepo dependencies (Nx)
npm install

# Install frontend dependencies
npm --prefix frontend install
```

### 4. Run Services
You can run via Nx or directly:

```bash
# Using Nx
npx nx run backend:bootRun
npx nx run frontend:dev

# Or directly
# Backend (Terminal 1):
./gradlew bootRun

# Frontend (Terminal 2):
npm --prefix frontend run dev
```

---

## Testing & Verification

Run the comprehensive test suite across the monorepo:

### 1. Nx Monorepo Commands
```bash
# Run all unit and integration tests across projects
npm test
# or: npx nx run-many -t test

# Run type checking across both projects
npm run typecheck

# Run linting across both projects
npm run lint

# Run build across all projects
npm run build

# Run Playwright browser end-to-end smoke tests
npm run test:e2e
```

### 2. Backend Direct Commands
```bash
# Run unit tests, WebMvcTest slices, and security integration tests
./gradlew test

# Generate Javadoc documentation
./gradlew javadoc

# Package executable bootJar
./gradlew bootJar
```

### 3. Frontend Direct Commands
```bash
# TypeScript compiler type check
npm --prefix frontend run typecheck

# Unit tests for workspace reducer
npm --prefix frontend test

# Production build bundle
npm --prefix frontend run build
```

---

## Documentation Index

Detailed architectural and operational documentation can be found in the `/docs` directory:

- [Setup Guide](SETUP.md) - Host machine setup, database requirements, and environment variables.
- [REST API Specification](docs/REST_API.md) - Endpoints, request/response contracts, and error structures.
- [Cryptographic Details](docs/ENCRYPTION.md) - AES-128-GCM cipher design, ownership boundaries, and IV handling.
- [Containers Guide](docs/CONTAINERS.md) - Dockerfile multi-stage builds and Compose orchestration.
- [Manual Testing](docs/MANUAL_TESTING.md) - PowerShell and curl scripts for manual smoke testing.
- [CI/CD Workflow](docs/CI-CD.md) - GitHub Actions pipelines and local verification checks.
