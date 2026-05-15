package com.ragitene.flutterbackendjava.auth.dto;

import com.ragitene.flutterbackendjava.auth.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SendOtpRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be a valid 10-digit Indian number")
        String mobileNumber,
        @NotNull OtpPurpose purpose
) {
}
