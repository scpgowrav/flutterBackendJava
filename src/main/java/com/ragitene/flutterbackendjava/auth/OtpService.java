package com.ragitene.flutterbackendjava.auth;

import com.ragitene.flutterbackendjava.config.AppProperties;
import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class OtpService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    public OtpService(PasswordEncoder passwordEncoder, AppProperties properties) {
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    public String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    public String hashOtp(String otp) {
        return passwordEncoder.encode(otp);
    }

    public boolean matches(String rawOtp, String otpHash) {
        return passwordEncoder.matches(rawOtp, otpHash);
    }

    public Instant expiresAt() {
        return Instant.now().plusSeconds(properties.otp().expiresInMinutes() * 60L);
    }
}
