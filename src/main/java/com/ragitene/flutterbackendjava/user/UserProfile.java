package com.ragitene.flutterbackendjava.user;

import java.time.Instant;
import java.util.UUID;

public record UserProfile(
        UUID id,
        String fullName,
        String email,
        String mobileNumber,
        UserRole role,
        AuthProvider authProvider,
        boolean isEmailVerified,
        boolean isMobileVerified,
        UserStatus status,
        Instant lastLoginAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserProfile from(User user) {
        return new UserProfile(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getRole(),
                user.getAuthProvider(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                user.getStatus(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
