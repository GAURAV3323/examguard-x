package com.examguard.question.controller;

import com.examguard.question.entity.Question;
import com.examguard.question.service.QuestionService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(
            QuestionService questionService) {

        this.questionService = questionService;
    }

    // ==========================================
    // CREATE QUESTION
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @PostMapping("/exam/{examId}")
    public Question createQuestion(
            @PathVariable Long examId,
            @RequestBody Question question) {

        return questionService.createQuestion(
                examId,
                question
        );
    }

    // ==========================================
    // GET QUESTION
    // ==========================================

    @GetMapping("/{id}")
    public Question getQuestion(
            @PathVariable Long id) {

        return questionService.getQuestion(id);
    }

    // ==========================================
    // GET QUESTIONS FOR EXAM
    // ==========================================

    @GetMapping("/exam/{examId}")
    public List<Question> getQuestionsByExam(
            @PathVariable Long examId) {

        return questionService
                .getQuestionsByExam(examId);
    }

    // ==========================================
    // DELETE QUESTION
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    @DeleteMapping("/{id}")
    public String deleteQuestion(
            @PathVariable Long id) {

        questionService.deleteQuestion(id);

        return "Question deleted successfully";
    }
}