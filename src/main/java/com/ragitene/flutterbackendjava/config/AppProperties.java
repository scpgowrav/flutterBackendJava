package com.ragitene.flutterbackendjava.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(@Valid Jwt jwt, @Valid Otp otp, @Valid Security security) {
    public record Jwt(
            @NotBlank String accessSecret,
            @NotBlank String refreshSecret,
            @NotBlank String accessExpiresIn,
            @NotBlank String refreshExpiresIn
    ) {
    }

    public record Otp(@Min(1) int expiresInMinutes, @Min(1) int maxAttempts) {
    }

    public record Security(@NotBlank String allowedOrigins) {
    }
}
