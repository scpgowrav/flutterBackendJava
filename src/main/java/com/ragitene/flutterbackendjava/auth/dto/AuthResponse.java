package com.ragitene.flutterbackendjava.auth.dto;

import com.ragitene.flutterbackendjava.user.UserProfile;

public record AuthResponse(String accessToken, String refreshToken, UserProfile user) {
}
