# Flutter Backend Java

Spring Boot implementation of the existing Node.js Flutter auth backend.

It keeps the same API surface and response contract:

- `GET /health`
- `POST /api/v1/auth/signup/email`
- `POST /api/v1/auth/login/email`
- `POST /api/v1/auth/otp/send`
- `POST /api/v1/auth/otp/verify`
- `POST /api/v1/auth/refresh-token`
- `GET /api/v1/users/me`
- `PATCH /api/v1/users/me`
- `DELETE /api/v1/users/me`

## Stack

- Java 21
- Spring Boot 3
- Spring Web, Validation, Security, Data JPA
- PostgreSQL
- Flyway migrations
- BCrypt password and OTP hashing
- JWT access and refresh tokens

## Local Setup

Install JDK 21 and Maven, then run PostgreSQL and start the API:

```bash
mvn spring-boot:run
```

The API uses port `4000` by default.

## Docker Setup

```bash
docker compose up --build
```

The API will be available at:

```bash
http://localhost:4000
```

## Environment

```env
PORT=4000
DATABASE_URL=jdbc:postgresql://localhost:5432/flutter_auth
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres
JWT_ACCESS_SECRET=replace-with-a-long-random-access-secret-12345
JWT_REFRESH_SECRET=replace-with-a-long-random-refresh-secret-12345
JWT_ACCESS_EXPIRES_IN=15m
JWT_REFRESH_EXPIRES_IN=7d
OTP_EXPIRES_IN_MINUTES=5
OTP_MAX_ATTEMPTS=5
CORS_ALLOWED_ORIGINS=*
```

## Response Format

Success:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {}
}
```

Error:

```json
{
  "success": false,
  "message": "Invalid credentials",
  "errors": []
}
```
