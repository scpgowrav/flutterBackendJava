package com.ragitene.flutterbackendjava.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    Optional<User> findByMobileNumber(String mobileNumber);

    Optional<User> findByIdAndStatus(UUID id, UserStatus status);

    boolean existsByEmail(String email);
}
