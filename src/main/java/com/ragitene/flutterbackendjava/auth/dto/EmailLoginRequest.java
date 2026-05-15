package com.ragitene.flutterbackendjava.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailLoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    public String normalizedEmail() {
        return email.trim().toLowerCase();
    }
}
