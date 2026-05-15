package com.ragitene.flutterbackendjava.security;

import com.ragitene.flutterbackendjava.user.UserRole;
import java.util.UUID;

public record JwtPayload(UUID subject, UserRole role) {
}
