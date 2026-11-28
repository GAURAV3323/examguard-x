package com.examguard.exam.controller;

import com.examguard.exam.dto.AnswerRequest;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.service.StudentAnswerService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answers")
public class StudentAnswerController {

    private final StudentAnswerService studentAnswerService;

    public StudentAnswerController(
            StudentAnswerService studentAnswerService) {

        this.studentAnswerService = studentAnswerService;
    }

    // ==========================================
    // SUBMIT / UPDATE ANSWER
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/attempt/{attemptId}")
    public StudentAnswer submitAnswer(
            @PathVariable Long attemptId,
            @RequestBody AnswerRequest request) {

        return studentAnswerService.submitAnswer(
                attemptId,
                request
        );
    }

    // ==========================================
    // GET ALL ANSWERS OF ATTEMPT
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}")
    public List<StudentAnswer> getAttemptAnswers(
            @PathVariable Long attemptId) {

        return studentAnswerService
                .getAttemptAnswers(attemptId);
    }

    // ==========================================
    // CALCULATE SCORE
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}/score")
    public int calculateScore(
            @PathVariable Long attemptId) {

        return studentAnswerService
                .calculateScore(attemptId);
    }
}