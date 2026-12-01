
package com.examguard.exam.controller;

import com.examguard.exam.entity.AttemptStatus;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.service.ExamAttemptService;
import com.examguard.exam.service.StudentAnswerService;
import com.examguard.user.entity.User;
import com.examguard.user.repository.UserRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/answers")
public class StudentAnswerController {

    private final StudentAnswerService studentAnswerService;
    private final ExamAttemptService examAttemptService;
    private final UserRepository userRepository;

    public StudentAnswerController(
            StudentAnswerService studentAnswerService,
            ExamAttemptService examAttemptService,
            UserRepository userRepository) {

        this.studentAnswerService = studentAnswerService;
        this.examAttemptService = examAttemptService;
        this.userRepository = userRepository;
    }

    // SUBMIT / UPDATE ANSWER
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/attempt/{attemptId}")
    public StudentAnswer submitAnswer(
            @PathVariable Long attemptId,
            @RequestBody com.examguard.exam.dto.AnswerRequest request,
            Principal principal) {

        verifyStudentOwnsAttempt(attemptId, principal);

        return studentAnswerService.submitAnswer(
                attemptId,
                request
        );
    }

    // GET ALL ANSWERS OF ATTEMPT
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}")
    public List<StudentAnswer> getAttemptAnswers(
            @PathVariable Long attemptId,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(attemptId);

        User user = getAuthenticatedUser(principal);

        if (!hasPrivilegedRole(user)) {

            verifyOwnership(attempt, user);

            if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
                throw new RuntimeException(
                        "Answers cannot be viewed before submission");
            }
        }

        return studentAnswerService.getAttemptAnswers(attemptId);
    }

    // CALCULATE SCORE
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}/score")
    public int calculateScore(
            @PathVariable Long attemptId,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(attemptId);

        User user = getAuthenticatedUser(principal);

        if (!hasPrivilegedRole(user)) {

            verifyOwnership(attempt, user);

            if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
                throw new RuntimeException(
                        "Score is available only after submission");
            }
        }

        return studentAnswerService.calculateScore(attemptId);
    }

    // GET AUTHENTICATED USER
    private User getAuthenticatedUser(Principal principal) {

        if (principal == null) {
            throw new RuntimeException("User is not authenticated");
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));
    }

    // VERIFY OWNERSHIP
    private void verifyStudentOwnsAttempt(
            Long attemptId,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(attemptId);

        User user = getAuthenticatedUser(principal);

        verifyOwnership(attempt, user);
    }

    private void verifyOwnership(
            ExamAttempt attempt,
            User user) {

        if (!attempt.getStudentId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to access this attempt");
        }
    }

    // CHECK ADMIN / EXAM OFFICER
    private boolean hasPrivilegedRole(User user) {

        return user.getRole() != null &&
                ("ADMIN".equals(user.getRole().name()) ||
                        "EXAM_OFFICER".equals(user.getRole().name()));
    }
}
