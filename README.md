# Bank App API

Documentation language: [English](README.md) | [Русский](README.ru.md)

Spring Boot REST API for bank card management and transfers.

## Stack

- Java 21, Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- OpenAPI (Swagger UI)
- MapStruct + Lombok
- JUnit 5 / Spring Boot Test
- Docker / Docker Compose

## Features

- Authentication (`register`, `login`) with JWT
- Role-based access (`ROLE_USER`, `ROLE_ADMIN`)
- Users API (`/users/me`, `/users` for admin)
- Cards API with filtering and pagination
- Transfer API between cards
- Encrypted card number at rest via JPA converter (`CardNumberEncryption`)
- Masked card number in all API responses
- Localization (`Accept-Language: en` or `ru`)

## Project Structure

Entities are kept inside feature packages and referenced across features through JPA relationships.

- `feature/auth`
- `feature/user`
- `feature/card`
- `feature/transfer`
- `common/*` for shared config/security/util/exception classes

## Run locally

### Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 16 (or Docker)

### Development profile (`dev`)

Update `src/main/resources/application.yml` if needed. Default DB config:

- `jdbc:postgresql://localhost:5432/bank_db`
- user: `bank_user`
- password: `bank_password`

Run:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Run tests

```bash
mvn test
```

## Run with Docker Compose

```bash
docker compose up --build
```

App: `http://localhost:8080`

## Deploy to hosting

This app can be deployed to any host that supports Docker or Java.

### Required environment variables

- `SPRING_PROFILES_ACTIVE=dev`
- `JWT_SECRET=your-long-random-secret-at-least-32-chars`
- `CARD_ENCRYPTION_KEY=<base64-encoded AES key>`
- `CARD_HASH_SECRET=<long-random-secret-for-HMAC>`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db>`
- `SPRING_DATASOURCE_USERNAME=<db_user>`
- `SPRING_DATASOURCE_PASSWORD=<db_password>`

### Example 1: VPS (Ubuntu) with Docker

```bash
# 1) connect to server
ssh user@your-server-ip

# 2) install Docker + Compose (if not installed)
sudo apt update
sudo apt install -y docker.io docker-compose-plugin
sudo systemctl enable --now docker

# 3) clone project
git clone <your-repository-url> bank-app-api
cd bank-app-api

# 4) start app + postgres
docker compose up -d --build

# 5) check logs
docker compose logs -f bank-app
```

### Example 2: Render (Docker Web Service)

1. Push project to GitHub.
2. In Render create PostgreSQL service.
3. Create Web Service from repository and select `Dockerfile`.
4. Add environment variables from the list above.
5. Set `SPRING_DATASOURCE_URL` to Render PostgreSQL internal URL.
6. Deploy and open `/swagger-ui.html` after build finishes.

### Example 3: Railway

1. Create a new project in Railway and connect GitHub repository.
2. Add PostgreSQL plugin in Railway project.
3. Configure variables (`JWT_SECRET`, `SPRING_PROFILES_ACTIVE`, datasource vars).
4. Deploy from `Dockerfile`.
5. Use generated public domain for API access.

### Production notes

- Use a strong JWT secret and never commit it to git.
- Use managed PostgreSQL backups.
- Configure reverse proxy (Nginx/Caddy) and HTTPS (Let's Encrypt) for custom domains.
- Add monitoring/logging before production traffic.

## Swagger/OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Default sample users (Liquibase)

Password for both users: `password`

- `admin@bank.local` (`ROLE_ADMIN`)
- `user@bank.local` (`ROLE_USER`)

## API Overview

### Auth

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

### Users

- `GET /api/v1/users/me`
- `GET /api/v1/users?fullName=` (admin)

### Cards

- `POST /api/v1/cards` (admin)
- `PATCH /api/v1/cards/{cardId}/status` (admin)
- `GET /api/v1/cards` (admin)
- `GET /api/v1/cards/me` (user)

Card filtering supports:

- `status`
- `expiryBefore` (date)
- `expiryAfter` (date)
- `ownerName` (admin only endpoint)

Pagination defaults to `page=0&size=10`.

### Transfers

- `POST /api/v1/transfers`

## Security notes

- JWT secret is externalized via `JWT_SECRET`
- JWT validation enforces issuer/audience with clock skew tolerance
- Login is protected by in-memory brute-force throttling
- Card number encryption uses AES-GCM utility + JPA converter for transparent persistence
- Card uniqueness uses HMAC-SHA256 hash storage (`card_number_hash`) instead of plaintext/encrypted equality checks
- Strict HTTP headers are enabled (CSP, HSTS, frame deny, referrer policy, permissions policy)
- CORS is explicitly configured via `CORS_ALLOWED_ORIGINS`
- DTOs are used for all API responses/requests; entities are never returned directly

## Example login request

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@bank.local","password":"password"}'
```

## Localization

Use header:

- `Accept-Language: en`
- `Accept-Language: ru`
