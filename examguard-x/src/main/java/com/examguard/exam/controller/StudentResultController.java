package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamResult;
import com.examguard.exam.service.ExamResultService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/results")
public class StudentResultController {

    private final ExamResultService examResultService;

    public StudentResultController(
            ExamResultService examResultService) {

        this.examResultService = examResultService;
    }

    // ==========================================
    // GET MY RESULT
    // ==========================================

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/{attemptId}")
    public ExamResult getMyResult(
            @PathVariable Long attemptId) {

        return examResultService
                .getResult(attemptId);
    }
}