package com.examguard.user.service;

import com.examguard.user.dto.UserRegistrationRequest;
import com.examguard.user.entity.User;
import com.examguard.user.entity.UserRole;
import com.examguard.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(UserRegistrationRequest request) {

        if (userRepository
                .findByEmail(request.getEmail())
                .isPresent()) {

            throw new RuntimeException(
                    "User with this email already exists"
            );
        }

        User user = new User();

        user.setName(request.getName());

        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        if (request.getRole() != null
                && !request.getRole().isBlank()) {

            user.setRole(
                    UserRole.valueOf(
                            request.getRole().toUpperCase()
                    )
            );
        } else {

            user.setRole(
                    UserRole.EXAMINER
            );
        }

        user.setActive(true);

        return userRepository.save(user);
    }
}