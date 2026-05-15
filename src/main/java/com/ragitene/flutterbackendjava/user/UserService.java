package com.ragitene.flutterbackendjava.user;

import com.ragitene.flutterbackendjava.common.AppException;
import com.ragitene.flutterbackendjava.user.dto.UpdateMeRequest;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfile getMe(UUID userId) {
        User user = findActiveUser(userId);
        return UserProfile.from(user);
    }

    @Transactional
    public UserProfile updateMe(UUID userId, UpdateMeRequest request) {
        User user = findActiveUser(userId);
        if (request.mobileNumber() != null && !request.mobileNumber().equals(user.getMobileNumber())) {
            userRepository.findByMobileNumber(request.mobileNumber())
                    .filter(existing -> !existing.getId().equals(userId))
                    .ifPresent(existing -> {
                        throw new AppException("Mobile number already exists", HttpStatus.CONFLICT);
                    });
            user.setMobileVerified(false);
        }

        if (request.fullName() != null) {
            user.setFullName(request.fullName().trim());
        }
        if (request.mobileNumber() != null) {
            user.setMobileNumber(request.mobileNumber());
        }

        return UserProfile.from(userRepository.save(user));
    }

    @Transactional
    public void deleteMe(UUID userId) {
        User user = findActiveUser(userId);
        user.setStatus(UserStatus.DELETED);
        userRepository.save(user);
    }

    private User findActiveUser(UUID userId) {
        return userRepository.findByIdAndStatus(userId, UserStatus.ACTIVE)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }
}
