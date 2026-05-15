package com.ragitene.flutterbackendjava.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyOtpRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be a valid 10-digit Indian number")
        String mobileNumber,
        @NotBlank
        @Pattern(regexp = "^\\d{6}$", message = "OTP must be a 6-digit code")
        String otp,
        @Size(min = 2, max = 100) String fullName
) {
}
