package com.examguard.exam.controller;

import com.examguard.exam.entity.ExamStatus;
import com.examguard.exam.entity.OnlineExam;
import com.examguard.exam.service.OnlineExamService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class OnlineExamController {

    private final OnlineExamService onlineExamService;

    public OnlineExamController(
            OnlineExamService onlineExamService) {

        this.onlineExamService = onlineExamService;
    }

    // ==========================================
    // CREATE ONLINE EXAM
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping
    public OnlineExam createExam(
            @Valid @RequestBody OnlineExam exam) {

        return onlineExamService.createExam(exam);
    }

    // ==========================================
    // GET ALL EXAMS
    // ==========================================

    @GetMapping
    public List<OnlineExam> getAllExams() {

        return onlineExamService.getAllExams();
    }

    // ==========================================
    // GET EXAM BY ID
    // ==========================================

    @GetMapping("/{id}")
    public OnlineExam getExamById(
            @PathVariable Long id) {

        return onlineExamService.getExamById(id);
    }

    // ==========================================
    // GET EXAMS BY STATUS
    // ==========================================

    @GetMapping("/status/{status}")
    public List<OnlineExam> getExamsByStatus(
            @PathVariable ExamStatus status) {

        return onlineExamService
                .getExamsByStatus(status);
    }

    // ==========================================
    // START EXAM
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/start")
    public OnlineExam startExam(
            @PathVariable Long id) {

        return onlineExamService.startExam(id);
    }

    // ==========================================
    // COMPLETE EXAM
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/complete")
    public OnlineExam completeExam(
            @PathVariable Long id) {

        return onlineExamService.completeExam(id);
    }

    // ==========================================
    // CANCEL EXAM
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/{id}/cancel")
    public OnlineExam cancelExam(
            @PathVariable Long id) {

        return onlineExamService.cancelExam(id);
    }
}

