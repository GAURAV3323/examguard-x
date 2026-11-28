package com.examguard.user.config;

import com.examguard.user.entity.User;
import com.examguard.user.entity.UserRole;
import com.examguard.user.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createTestUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = "admin@examguard.com";

            if (userRepository.findByEmail(email).isEmpty()) {

                User user = new User();

                user.setName("ExamGuard Admin");
                user.setEmail(email);

                user.setPassword(
                        passwordEncoder.encode("Admin@123")
                );

                user.setRole(UserRole.ADMIN);
                user.setActive(true);

                userRepository.save(user);

                System.out.println(
                        "======================================"
                );

                System.out.println(
                        "EXAMGUARD TEST USER CREATED"
                );

                System.out.println(
                        "Email: admin@examguard.com"
                );

                System.out.println(
                        "Password: Admin@123"
                );

                System.out.println(
                        "Role: ADMIN"
                );

                System.out.println(
                        "======================================"
                );
            }
        };
    }
}