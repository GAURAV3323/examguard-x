
package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamActivity;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.service.ExamActivityService;
import com.examguard.exam.service.ExamAttemptService;
import com.examguard.user.entity.User;
import com.examguard.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam-activities")
public class ExamActivityController {

    private final ExamActivityService activityService;
    private final ExamAttemptService attemptService;
    private final UserRepository userRepository;

    public ExamActivityController(
            ExamActivityService activityService,
            ExamAttemptService attemptService,
            UserRepository userRepository) {

        this.activityService = activityService;
        this.attemptService = attemptService;
        this.userRepository = userRepository;
    }

    // Record activity for the authenticated student's attempt
    @PostMapping("/attempt/{attemptId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ExamActivity> recordActivity(
            @PathVariable Long attemptId,
            @RequestBody ExamActivity activity,
            Principal principal) {

        ExamAttempt attempt = attemptService.getAttempt(attemptId);
        User user = getAuthenticatedUser(principal);

        verifyOwnership(attempt, user);

        ExamActivity saved =
                activityService.recordActivity(attemptId, activity);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get activity history for an attempt
    @GetMapping("/attempt/{attemptId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    public ResponseEntity<List<ExamActivity>> getActivities(
            @PathVariable Long attemptId,
            Principal principal) {

        ExamAttempt attempt = attemptService.getAttempt(attemptId);
        User user = getAuthenticatedUser(principal);

        if (!hasPrivilegedRole(user)) {
            verifyOwnership(attempt, user);
        }

        return ResponseEntity.ok(
                activityService.getActivitiesByAttempt(attemptId));
    }

    // Run Isolation Forest analysis
    @PostMapping("/analyze/{attemptId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    public ResponseEntity<Map<String, Object>> analyzeAttempt(
            @PathVariable Long attemptId) {

        Map<String, Object> result =
                activityService.analyzeAttempt(attemptId);

        return ResponseEntity.ok(result);
    }

    private User getAuthenticatedUser(Principal principal) {

        if (principal == null) {
            throw new RuntimeException("User is not authenticated");
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));
    }

    private void verifyOwnership(ExamAttempt attempt, User user) {

        if (attempt.getStudentId() == null
                || !attempt.getStudentId().equals(user.getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this attempt");
        }
    }

    private boolean hasPrivilegedRole(User user) {

        return user.getRole() != null
                && ("ADMIN".equals(user.getRole().name())
                || "EXAM_OFFICER".equals(user.getRole().name()));
    }
}
