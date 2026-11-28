package com.examguard.user.controller;

import com.examguard.user.dto.UserRegistrationRequest;
import com.examguard.user.entity.User;
import com.examguard.user.service.UserRegistrationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserRegistrationController {

    private final UserRegistrationService userRegistrationService;

    public UserRegistrationController(
            UserRegistrationService userRegistrationService) {

        this.userRegistrationService =
                userRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody UserRegistrationRequest request) {

        try {

            User user =
                    userRegistrationService.register(
                            request
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(
                            Map.of(
                                    "message",
                                    "User registered successfully",

                                    "userId",
                                    user.getId(),

                                    "name",
                                    user.getName(),

                                    "email",
                                    user.getEmail(),

                                    "role",
                                    user.getRole().name()
                            )
                    );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    "Invalid role. Use ADMIN, EXAMINER or EXAM_OFFICER"
                            )
                    );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    e.getMessage()
                            )
                    );
        }
    }
}