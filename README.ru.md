# Bank App API

REST API на Spring Boot для управления банковскими картами и переводами.

## Стек

- Java 21, Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- OpenAPI (Swagger UI)
- MapStruct + Lombok
- JUnit 5 / Spring Boot Test
- Docker / Docker Compose

## Возможности

- Аутентификация (`register`, `login`) через JWT
- Ролевой доступ (`ROLE_USER`, `ROLE_ADMIN`)
- API пользователей (`/users/me`, `/users` для администратора)
- API карт с фильтрацией и пагинацией
- API переводов между картами
- Шифрование номера карты в БД через JPA-конвертер (`CardNumberEncryption`)
- Маскирование номера карты во всех API-ответах
- Локализация (`Accept-Language: en` или `ru`)

## Структура проекта

Сущности находятся внутри feature-пакетов и связаны между собой через JPA relationships.

- `feature/auth`
- `feature/user`
- `feature/card`
- `feature/transfer`
- `common/*` для общих config/security/util/exception классов

## Запуск локально

### Требования

- Java 21
- Maven 3.9+
- PostgreSQL 16 (или Docker)

### Профиль разработки (`dev`)

При необходимости обновите `src/main/resources/application.yml`. Конфигурация БД по умолчанию:

- `jdbc:postgresql://localhost:5432/bank_db`
- пользователь: `bank_user`
- пароль: `bank_password`

Запуск:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Запуск тестов

```bash
mvn test
```

## Запуск через Docker Compose

```bash
docker compose up --build
```

Приложение: `http://localhost:8080`

## Деплой на хостинг

Приложение можно развернуть на любом хостинге с поддержкой Docker или Java.

### Обязательные переменные окружения

- `SPRING_PROFILES_ACTIVE=dev`
- `JWT_SECRET=your-long-random-secret-at-least-32-chars`
- `CARD_ENCRYPTION_KEY=<base64-encoded AES key>`
- `CARD_HASH_SECRET=<long-random-secret-for-HMAC>`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db>`
- `SPRING_DATASOURCE_USERNAME=<db_user>`
- `SPRING_DATASOURCE_PASSWORD=<db_password>`

### Пример 1: VPS (Ubuntu) с Docker

```bash
# 1) подключиться к серверу
ssh user@your-server-ip

# 2) установить Docker + Compose (если еще не установлены)
sudo apt update
sudo apt install -y docker.io docker-compose-plugin
sudo systemctl enable --now docker

# 3) клонировать проект
git clone <your-repository-url> bank-app-api
cd bank-app-api

# 4) запустить приложение + postgres
docker compose up -d --build

# 5) проверить логи
docker compose logs -f bank-app
```

### Пример 2: Render (Docker Web Service)

1. Загрузите проект в GitHub.
2. В Render создайте PostgreSQL service.
3. Создайте Web Service из репозитория и выберите `Dockerfile`.
4. Добавьте переменные окружения из списка выше.
5. Укажите `SPRING_DATASOURCE_URL` на внутренний URL базы Render.
6. Выполните деплой и откройте `/swagger-ui.html` после завершения сборки.

### Пример 3: Railway

1. Создайте новый проект в Railway и подключите GitHub-репозиторий.
2. Добавьте PostgreSQL plugin в проект.
3. Настройте переменные (`JWT_SECRET`, `SPRING_PROFILES_ACTIVE`, datasource vars).
4. Запустите деплой из `Dockerfile`.
5. Используйте сгенерированный публичный домен для доступа к API.

### Рекомендации для production

- Используйте надежный JWT secret и не храните его в git.
- Включите резервное копирование PostgreSQL.
- Настройте reverse proxy (Nginx/Caddy) и HTTPS (Let's Encrypt) для домена.
- Добавьте мониторинг и логирование перед боевой нагрузкой.

## Swagger/OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Тестовые пользователи по умолчанию (Liquibase)

Пароль для обоих пользователей: `password`

- `admin@bank.local` (`ROLE_ADMIN`)
- `user@bank.local` (`ROLE_USER`)

## Обзор API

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

Поддерживаемые фильтры для карт:

- `status`
- `expiryBefore` (дата)
- `expiryAfter` (дата)
- `ownerName` (только для admin endpoint)

Пагинация по умолчанию: `page=0&size=10`.

### Transfers

- `POST /api/v1/transfers`

## Безопасность

- JWT secret задается через переменную окружения `JWT_SECRET`
- Валидация JWT дополнительно проверяет issuer/audience с учетом допустимого clock skew
- Вход защищен от brute-force через ограничение частоты неуспешных попыток
- Шифрование номера карты выполняется через AES-GCM utility + JPA converter (прозрачно для сервисного слоя)
- Уникальность карты контролируется через HMAC-SHA256 hash (`card_number_hash`), без хранения открытого номера
- Включены строгие HTTP security headers (CSP, HSTS, запрет frame, referrer policy, permissions policy)
- CORS настраивается явно через `CORS_ALLOWED_ORIGINS`
- Для всех запросов/ответов используются DTO; сущности напрямую в API не отдаются

## Пример запроса логина

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@bank.local","password":"password"}'
```

## Локализация

Используйте заголовок:

- `Accept-Language: en`
- `Accept-Language: ru`
