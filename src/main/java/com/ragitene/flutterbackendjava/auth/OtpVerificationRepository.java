package com.ragitene.flutterbackendjava.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, UUID> {
    Optional<OtpVerification> findFirstByMobileNumberAndUsedFalseOrderByCreatedAtDesc(String mobileNumber);
}
