# Flutter Backend Java - Project Flow

This file explains how the Spring Boot auth microservice works from request to database and back to the Flutter app.

## 1. High-Level Connection Flow

```mermaid
flowchart TD
    A[Flutter App / Client] --> B[Spring Boot API]

    B --> C{Route}

    C -->|GET /health| H[HealthController]

    C -->|/api/v1/auth/*| D[AuthController]
    C -->|/api/v1/users/me| E[JwtAuthenticationFilter]

    E -->|Valid Bearer Token| F[UserController]
    E -->|Missing / Invalid Token| X[401 Unauthorized]

    D --> G[AuthService]
    F --> I[UserService]

    G --> J[UserRepository]
    G --> K[OtpVerificationRepository]
    I --> J

    J --> L[(PostgreSQL users table)]
    K --> M[(PostgreSQL otp_verifications table)]

    G --> N[JwtService]
    G --> O[OtpService]
    G --> P[BCrypt PasswordEncoder]

    N --> Q[Access Token / Refresh Token]
    O --> R[Generate OTP + Hash OTP]

    B --> S[ApiResponse]
    S --> A
```

## 2. Email Signup Flow

```mermaid
sequenceDiagram
    participant Flutter
    participant AuthController
    participant AuthService
    participant UserRepo
    participant BCrypt
    participant JwtService
    participant DB

    Flutter->>AuthController: POST /api/v1/auth/signup/email
    AuthController->>AuthService: signupWithEmail(request)
    AuthService->>UserRepo: check email exists
    UserRepo->>DB: SELECT user by email
    DB-->>UserRepo: no user

    AuthService->>BCrypt: hash password
    BCrypt-->>AuthService: passwordHash

    AuthService->>UserRepo: save new user
    UserRepo->>DB: INSERT users

    AuthService->>JwtService: generate access + refresh tokens
    JwtService-->>AuthService: tokens

    AuthService-->>AuthController: AuthResponse
    AuthController-->>Flutter: success + tokens + user
```

## 3. Email Login Flow

```mermaid
sequenceDiagram
    participant Flutter
    participant AuthController
    participant AuthService
    participant UserRepo
    participant BCrypt
    participant JwtService
    participant DB

    Flutter->>AuthController: POST /api/v1/auth/login/email
    AuthController->>AuthService: loginWithEmail(request)

    AuthService->>UserRepo: find by email
    UserRepo->>DB: SELECT user
    DB-->>UserRepo: user

    AuthService->>BCrypt: compare password
    BCrypt-->>AuthService: valid / invalid

    alt invalid password
        AuthService-->>Flutter: 401 Invalid credentials
    else valid password
        AuthService->>UserRepo: update lastLoginAt
        AuthService->>JwtService: generate tokens
        AuthService-->>AuthController: AuthResponse
        AuthController-->>Flutter: success + tokens + user
    end
```

## 4. OTP Login / Signup Flow

```mermaid
sequenceDiagram
    participant Flutter
    participant AuthController
    participant AuthService
    participant OtpService
    participant OtpRepo
    participant UserRepo
    participant JwtService
    participant DB

    Flutter->>AuthController: POST /api/v1/auth/otp/send
    AuthController->>AuthService: sendOtp()
    AuthService->>OtpService: generate OTP
    AuthService->>OtpService: hash OTP
    AuthService->>OtpRepo: save OTP verification
    OtpRepo->>DB: INSERT otp_verifications
    AuthController-->>Flutter: OTP sent

    Flutter->>AuthController: POST /api/v1/auth/otp/verify
    AuthController->>AuthService: verifyOtp()

    AuthService->>OtpRepo: find latest unused OTP
    OtpRepo->>DB: SELECT otp_verifications

    AuthService->>OtpService: compare OTP

    alt invalid / expired / too many attempts
        AuthService-->>Flutter: error response
    else valid OTP
        AuthService->>OtpRepo: mark OTP used
        AuthService->>UserRepo: find user by mobile
        alt existing user
            AuthService->>UserRepo: update verified + lastLoginAt
        else new user
            AuthService->>UserRepo: create mobile OTP user
        end
        AuthService->>JwtService: generate tokens
        AuthController-->>Flutter: success + tokens + user
    end
```

## 5. Protected Users API Flow

This applies to:

- `GET /api/v1/users/me`
- `PATCH /api/v1/users/me`
- `DELETE /api/v1/users/me`

```mermaid
sequenceDiagram
    participant Flutter
    participant JwtFilter
    participant JwtService
    participant UserRepo
    participant UserController
    participant UserService
    participant DB

    Flutter->>JwtFilter: Request with Authorization: Bearer token

    JwtFilter->>JwtService: verify access token
    JwtService-->>JwtFilter: user id + role

    JwtFilter->>UserRepo: find active user
    UserRepo->>DB: SELECT user WHERE status ACTIVE

    alt token invalid or user inactive
        JwtFilter-->>Flutter: 401 Unauthorized
    else valid
        JwtFilter->>UserController: continue request
        UserController->>UserService: call user operation
        UserService->>UserRepo: read/update user
        UserRepo->>DB: SELECT/UPDATE users
        UserService-->>UserController: UserProfile or success
        UserController-->>Flutter: ApiResponse
    end
```

## 6. Main Folder Responsibilities

```text
auth/
  AuthController.java
    Receives auth API requests.

  AuthService.java
    Main signup, login, OTP, and refresh-token business logic.

  OtpService.java
    Generates OTP, hashes OTP, checks OTP, calculates expiry.

  OtpVerification.java
    JPA entity for otp_verifications table.

  OtpVerificationRepository.java
    Database access for OTP records.

  dto/
    Request and response classes for auth APIs.

user/
  UserController.java
    Handles /api/v1/users/me APIs.

  UserService.java
    Profile fetch, update, and soft delete logic.

  User.java
    JPA entity for users table.

  UserProfile.java
    Safe user response object. Does not expose password_hash.

  UserRepository.java
    Database access for users.

security/
  JwtService.java
    Creates and verifies access/refresh tokens.

  JwtAuthenticationFilter.java
    Reads Bearer token and authenticates protected requests.

  AuthenticatedUser.java
    Stores logged-in user id and role inside Spring Security.

common/
  ApiResponse.java
    Standard success/error API response.

  AppException.java
    Custom exception with HTTP status.

  GlobalExceptionHandler.java
    Converts exceptions into JSON responses.

config/
  SecurityConfig.java
    Spring Security, CORS, stateless auth, BCrypt setup.

  AppProperties.java
    Reads app.jwt, app.otp, and app.security config.

resources/
  application.yml
    Main application configuration.

  db/migration/
    Flyway SQL database migrations.
```

## 7. Simple Mental Model

For public auth APIs:

```text
Flutter App
  -> AuthController
  -> AuthService
  -> Repository
  -> PostgreSQL
  -> JwtService / OtpService when needed
  -> ApiResponse back to Flutter
```

For protected user APIs:

```text
Flutter App
  -> JwtAuthenticationFilter
  -> JwtService verifies token
  -> User loaded from DB
  -> UserController
  -> UserService
  -> Repository
  -> PostgreSQL
  -> ApiResponse back to Flutter
```

## 8. Route Summary

| Method | Route | Purpose | Auth Required |
| --- | --- | --- | --- |
| GET | `/health` | Check service health | No |
| POST | `/api/v1/auth/signup/email` | Register with email/password | No |
| POST | `/api/v1/auth/login/email` | Login with email/password | No |
| POST | `/api/v1/auth/otp/send` | Generate and store OTP | No |
| POST | `/api/v1/auth/otp/verify` | Verify OTP and login/signup mobile user | No |
| POST | `/api/v1/auth/refresh-token` | Create new access token | No |
| GET | `/api/v1/users/me` | Get logged-in user profile | Yes |
| PATCH | `/api/v1/users/me` | Update logged-in user profile | Yes |
| DELETE | `/api/v1/users/me` | Soft delete logged-in user | Yes |
