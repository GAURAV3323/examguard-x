package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamResult;
import com.examguard.exam.service.ExamResultService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/results")
public class ExamResultController {

    private final ExamResultService examResultService;

    public ExamResultController(
            ExamResultService examResultService) {

        this.examResultService = examResultService;
    }

    // ==========================================
    // GENERATE / REGENERATE RESULT
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/attempt/{attemptId}/generate")
    public ExamResult generateResult(
            @PathVariable Long attemptId) {

        return examResultService
                .generateResult(attemptId);
    }

    // ==========================================
    // GET RESULT
    // ==========================================

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'EXAM_OFFICER')")
    @GetMapping("/attempt/{attemptId}")
    public ExamResult getResult(
            @PathVariable Long attemptId) {

        return examResultService
                .getResult(attemptId);
    }
}