CREATE TYPE "UserRole" AS ENUM ('USER', 'ADMIN');
CREATE TYPE "AuthProvider" AS ENUM ('EMAIL', 'MOBILE_OTP');
CREATE TYPE "UserStatus" AS ENUM ('ACTIVE', 'BLOCKED', 'DELETED');
CREATE TYPE "OtpPurpose" AS ENUM ('LOGIN', 'SIGNUP');

CREATE TABLE users (
    id UUID PRIMARY KEY,
    full_name TEXT,
    email TEXT UNIQUE,
    mobile_number TEXT UNIQUE,
    password_hash TEXT,
    role "UserRole" NOT NULL DEFAULT 'USER',
    auth_provider "AuthProvider" NOT NULL,
    is_email_verified BOOLEAN NOT NULL DEFAULT false,
    is_mobile_verified BOOLEAN NOT NULL DEFAULT false,
    status "UserStatus" NOT NULL DEFAULT 'ACTIVE',
    last_login_at TIMESTAMP(3),
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE otp_verifications (
    id UUID PRIMARY KEY,
    mobile_number TEXT NOT NULL,
    otp_hash TEXT NOT NULL,
    purpose "OtpPurpose" NOT NULL,
    expires_at TIMESTAMP(3) NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT false,
    attempt_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX otp_verifications_mobile_number_purpose_is_used_created_at_idx
    ON otp_verifications(mobile_number, purpose, is_used, created_at);
