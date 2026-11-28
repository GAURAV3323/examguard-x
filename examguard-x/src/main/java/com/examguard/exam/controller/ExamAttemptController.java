package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.ExamResult;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.service.ExamAttemptService;
import com.examguard.exam.service.ExamResultService;
import com.examguard.exam.service.StudentAnswerService;
import com.examguard.user.entity.User;
import com.examguard.user.repository.UserRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/exam-attempts")
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;
    private final ExamResultService examResultService;
    private final StudentAnswerService studentAnswerService;
    private final UserRepository userRepository;

    public ExamAttemptController(
            ExamAttemptService examAttemptService,
            ExamResultService examResultService,
            StudentAnswerService studentAnswerService,
            UserRepository userRepository) {

        this.examAttemptService = examAttemptService;
        this.examResultService = examResultService;
        this.studentAnswerService = studentAnswerService;
        this.userRepository = userRepository;
    }

    // ==========================================
    // START EXAM ATTEMPT
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/start/{examId}")
    public ExamAttempt startAttempt(
            @PathVariable Long examId,
            Principal principal) {

        User user = getAuthenticatedUser(principal);

        return examAttemptService.startAttempt(
                examId,
                user.getId(),
                user.getEmail()
        );
    }

    // ==========================================
    // GET ATTEMPT
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/{id}")
    public ExamAttempt getAttempt(
            @PathVariable Long id,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(id);

        User user = getAuthenticatedUser(principal);

        // Admin and Exam Officer can view any attempt
        if (hasPrivilegedRole(user)) {
            return attempt;
        }

        // Student can only view own attempt
        if (!attempt.getStudentId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to access this attempt"
            );
        }

        return attempt;
    }

    // ==========================================
    // GET MY ATTEMPTS
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/my")
    public List<ExamAttempt> getMyAttempts(
            Principal principal) {

        User user = getAuthenticatedUser(principal);

        return examAttemptService
                .getStudentAttempts(user.getId());
    }

    // ==========================================
    // GET EXAM ATTEMPTS
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/exam/{examId}")
    public List<ExamAttempt> getExamAttempts(
            @PathVariable Long examId) {

        return examAttemptService
                .getExamAttempts(examId);
    }

    // ==========================================
    // SUBMIT ATTEMPT
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{id}/submit")
    public ExamResult submitAttempt(
            @PathVariable Long id,
            Principal principal) {

        ExamAttempt attempt =
                verifyStudentOwnsAttempt(id, principal);

        // Calculate score on server
        int score =
                studentAnswerService
                        .calculateScore(id);

        examAttemptService.submitAttempt(
                attempt.getId(),
                score
        );

        return examResultService.generateResult(id);
    }

    // ==========================================
    // AUTO SUBMIT
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{id}/auto-submit")
    public ExamResult autoSubmitAttempt(
            @PathVariable Long id,
            Principal principal) {

        verifyStudentOwnsAttempt(id, principal);

        // Calculate score before auto submission
        int score =
                studentAnswerService
                        .calculateScore(id);

        ExamAttempt attempt =
                examAttemptService
                        .autoSubmitAttempt(id);

        // Store calculated score
        if (attempt.getScore() == null) {
            attempt.setScore(score);
        }

        return examResultService.generateResult(id);
    }

    // ==========================================
    // TERMINATE ATTEMPT
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/terminate")
    public ExamAttempt terminateAttempt(
            @PathVariable Long id) {

        return examAttemptService
                .terminateAttempt(id);
    }

    // ==========================================
    // GET RESULT
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/{id}/result")
    public ExamResult getResult(
            @PathVariable Long id,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(id);

        User user = getAuthenticatedUser(principal);

        if (!hasPrivilegedRole(user)
                && !attempt.getStudentId().equals(user.getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this result"
            );
        }

        return examResultService.getResult(id);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private User getAuthenticatedUser(
            Principal principal) {

        return userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Authenticated user not found"
                        ));
    }

    private ExamAttempt verifyStudentOwnsAttempt(
            Long attemptId,
            Principal principal) {

        ExamAttempt attempt =
                examAttemptService.getAttempt(attemptId);

        User user =
                getAuthenticatedUser(principal);

        if (!attempt.getStudentId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this attempt"
            );
        }

        return attempt;
    }

    private boolean hasPrivilegedRole(User user) {

        /*
         * Adjust these checks if your User entity
         * stores roles differently.
         */
        return user.getRole() != null
                && (
                user.getRole().name().equals("ADMIN")
                        || user.getRole().name().equals("EXAM_OFFICER")
        );
    }
}