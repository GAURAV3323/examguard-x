
package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.ExamResult;
import com.examguard.exam.service.ExamAttemptService;
import com.examguard.exam.service.ExamResultService;
import com.examguard.user.entity.User;
import com.examguard.user.repository.UserRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/results")
public class ExamResultController {

    private final ExamResultService examResultService;
    private final ExamAttemptService examAttemptService;
    private final UserRepository userRepository;

    public ExamResultController(
            ExamResultService examResultService,
            ExamAttemptService examAttemptService,
            UserRepository userRepository) {

        this.examResultService = examResultService;
        this.examAttemptService = examAttemptService;
        this.userRepository = userRepository;
    }

    // GENERATE RESULT
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/attempt/{attemptId}/generate")
    public ExamResult generateResult(
            @PathVariable Long attemptId,
            Principal principal) {

        verifyAccess(attemptId, principal);

        return examResultService.generateResult(attemptId);
    }

    // GET RESULT
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}")
    public ExamResult getResult(
            @PathVariable Long attemptId,
            Principal principal) {

        verifyAccess(attemptId, principal);

        return examResultService.getResult(attemptId);
    }

    // VERIFY ACCESS
    private void verifyAccess(
            Long attemptId,
            Principal principal) {

        if (principal == null) {
            throw new RuntimeException("User is not authenticated");
        }

        ExamAttempt attempt =
                examAttemptService.getAttempt(attemptId);

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));

        boolean privileged = user.getRole() != null &&
                ("ADMIN".equals(user.getRole().name()) ||
                        "EXAM_OFFICER".equals(user.getRole().name()));

        if (!privileged &&
                !attempt.getStudentId().equals(user.getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this result");
        }
    }
}
