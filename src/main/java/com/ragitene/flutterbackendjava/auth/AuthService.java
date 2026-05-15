package com.ragitene.flutterbackendjava.auth;

import com.ragitene.flutterbackendjava.auth.dto.AuthResponse;
import com.ragitene.flutterbackendjava.auth.dto.EmailLoginRequest;
import com.ragitene.flutterbackendjava.auth.dto.EmailSignupRequest;
import com.ragitene.flutterbackendjava.auth.dto.SendOtpRequest;
import com.ragitene.flutterbackendjava.auth.dto.VerifyOtpRequest;
import com.ragitene.flutterbackendjava.common.AppException;
import com.ragitene.flutterbackendjava.config.AppProperties;
import com.ragitene.flutterbackendjava.security.JwtPayload;
import com.ragitene.flutterbackendjava.security.JwtService;
import com.ragitene.flutterbackendjava.security.TokenPair;
import com.ragitene.flutterbackendjava.user.AuthProvider;
import com.ragitene.flutterbackendjava.user.User;
import com.ragitene.flutterbackendjava.user.UserProfile;
import com.ragitene.flutterbackendjava.user.UserRepository;
import com.ragitene.flutterbackendjava.user.UserStatus;
import java.time.Instant;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final AppProperties properties;
    private final Environment environment;

    public AuthService(
            UserRepository userRepository,
            OtpVerificationRepository otpVerificationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            OtpService otpService,
            AppProperties properties,
            Environment environment
    ) {
        this.userRepository = userRepository;
        this.otpVerificationRepository = otpVerificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.properties = properties;
        this.environment = environment;
    }

    @Transactional
    public AuthResponse signupWithEmail(EmailSignupRequest request) {
        String email = request.normalizedEmail();
        if (userRepository.existsByEmail(email)) {
            throw new AppException("Email already exists", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAuthProvider(AuthProvider.EMAIL);

        return buildAuthResponse(userRepository.save(user));
    }

    @Transactional
    public AuthResponse loginWithEmail(EmailLoginRequest request) {
        User user = userRepository.findByEmail(request.normalizedEmail())
                .orElseThrow(() -> new AppException("Invalid credentials", HttpStatus.UNAUTHORIZED));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AppException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }

        ensureActive(user);
        user.setLastLoginAt(Instant.now());
        return buildAuthResponse(userRepository.save(user));
    }

    @Transactional
    public Map<String, String> sendOtp(SendOtpRequest request) {
        String otp = otpService.generateOtp();
        OtpVerification verification = new OtpVerification();
        verification.setMobileNumber(request.mobileNumber());
        verification.setOtpHash(otpService.hashOtp(otp));
        verification.setPurpose(request.purpose());
        verification.setExpiresAt(otpService.expiresAt());
        otpVerificationRepository.save(verification);

        return isProduction() ? Map.of() : Map.of("otp", otp);
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        OtpVerification verification = otpVerificationRepository
                .findFirstByMobileNumberAndUsedFalseOrderByCreatedAtDesc(request.mobileNumber())
                .orElseThrow(() -> new AppException("Invalid OTP", HttpStatus.UNAUTHORIZED));

        if (verification.getAttemptCount() >= properties.otp().maxAttempts()) {
            throw new AppException("Maximum OTP attempts exceeded", HttpStatus.TOO_MANY_REQUESTS);
        }

        if (verification.getExpiresAt().isBefore(Instant.now())) {
            throw new AppException("OTP has expired", HttpStatus.UNAUTHORIZED);
        }

        if (!otpService.matches(request.otp(), verification.getOtpHash())) {
            verification.incrementAttemptCount();
            otpVerificationRepository.save(verification);
            throw new AppException("Invalid OTP", HttpStatus.UNAUTHORIZED);
        }

        verification.setUsed(true);
        otpVerificationRepository.save(verification);

        User user = userRepository.findByMobileNumber(request.mobileNumber())
                .map(existing -> updateOtpUser(existing, request))
                .orElseGet(() -> createOtpUser(request));

        return buildAuthResponse(userRepository.save(user));
    }

    public Map<String, String> refreshAccessToken(String refreshToken) {
        JwtPayload payload = jwtService.verifyRefreshToken(refreshToken);
        User user = userRepository.findByIdAndStatus(payload.subject(), UserStatus.ACTIVE)
                .orElseThrow(() -> new AppException("Unauthorized", HttpStatus.UNAUTHORIZED));
        return Map.of("accessToken", jwtService.generateAccessToken(new JwtPayload(user.getId(), user.getRole())));
    }

    private User updateOtpUser(User user, VerifyOtpRequest request) {
        ensureActive(user);
        if (user.getFullName() == null) {
            user.setFullName(request.fullName());
        }
        user.setMobileVerified(true);
        user.setLastLoginAt(Instant.now());
        return user;
    }

    private User createOtpUser(VerifyOtpRequest request) {
        User user = new User();
        user.setMobileNumber(request.mobileNumber());
        user.setFullName(request.fullName());
        user.setAuthProvider(AuthProvider.MOBILE_OTP);
        user.setMobileVerified(true);
        user.setLastLoginAt(Instant.now());
        return user;
    }

    private AuthResponse buildAuthResponse(User user) {
        TokenPair tokens = jwtService.generateTokenPair(new JwtPayload(user.getId(), user.getRole()));
        return new AuthResponse(tokens.accessToken(), tokens.refreshToken(), UserProfile.from(user));
    }

    private void ensureActive(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException("User account is not active", HttpStatus.FORBIDDEN);
        }
    }

    private boolean isProduction() {
        for (String profile : environment.getActiveProfiles()) {
            if ("production".equalsIgnoreCase(profile)) {
                return true;
            }
        }
        return false;
    }
}
