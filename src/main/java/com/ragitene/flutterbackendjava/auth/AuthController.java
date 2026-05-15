package com.ragitene.flutterbackendjava.auth;

import com.ragitene.flutterbackendjava.auth.dto.EmailLoginRequest;
import com.ragitene.flutterbackendjava.auth.dto.EmailSignupRequest;
import com.ragitene.flutterbackendjava.auth.dto.RefreshTokenRequest;
import com.ragitene.flutterbackendjava.auth.dto.SendOtpRequest;
import com.ragitene.flutterbackendjava.auth.dto.VerifyOtpRequest;
import com.ragitene.flutterbackendjava.common.ApiResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup/email")
    ResponseEntity<ApiResponse<?>> signupWithEmail(@Valid @RequestBody EmailSignupRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Signup successful", authService.signupWithEmail(request)));
    }

    @PostMapping("/login/email")
    ApiResponse<?> loginWithEmail(@Valid @RequestBody EmailLoginRequest request) {
        return ApiResponse.success("Login successful", authService.loginWithEmail(request));
    }

    @PostMapping("/otp/send")
    ApiResponse<Map<String, String>> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        return ApiResponse.success("OTP sent successfully", authService.sendOtp(request));
    }

    @PostMapping("/otp/verify")
    ApiResponse<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ApiResponse.success("OTP verified successfully", authService.verifyOtp(request));
    }

    @PostMapping("/refresh-token")
    ApiResponse<Map<String, String>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(
                "Access token refreshed successfully",
                authService.refreshAccessToken(request.refreshToken())
        );
    }
}
