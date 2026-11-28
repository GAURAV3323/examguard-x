package com.examguard.question.service;

import com.examguard.exam.entity.OnlineExam;
import com.examguard.exam.repository.OnlineExamRepository;
import com.examguard.question.entity.Question;
import com.examguard.question.repository.QuestionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final OnlineExamRepository onlineExamRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            OnlineExamRepository onlineExamRepository) {

        this.questionRepository = questionRepository;
        this.onlineExamRepository = onlineExamRepository;
    }

    // ==========================================
    // CREATE QUESTION
    // ==========================================

    public Question createQuestion(
            Long examId,
            Question question) {

        OnlineExam exam =
                onlineExamRepository.findById(examId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Online exam not found"
                                ));

        if (question.getQuestionText() == null
                || question.getQuestionText().isBlank()) {

            throw new RuntimeException(
                    "Question text is required"
            );
        }

        if (question.getOptionA() == null
                || question.getOptionB() == null
                || question.getOptionC() == null
                || question.getOptionD() == null) {

            throw new RuntimeException(
                    "All four options are required"
            );
        }

        if (question.getCorrectAnswer() == null
                || question.getCorrectAnswer().isBlank()) {

            throw new RuntimeException(
                    "Correct answer is required"
            );
        }

        if (question.getMarks() == null
                || question.getMarks() <= 0) {

            question.setMarks(1);
        }

        question.setExam(exam);

        return questionRepository.save(question);
    }

    // ==========================================
    // GET QUESTION
    // ==========================================

    public Question getQuestion(Long id) {

        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Question not found"
                        ));
    }

    // ==========================================
    // GET QUESTIONS FOR EXAM
    // ==========================================

    public List<Question> getQuestionsByExam(
            Long examId) {

        OnlineExam exam =
                onlineExamRepository.findById(examId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Online exam not found"
                                ));

        return questionRepository
                .findByExam(exam);
    }

    // ==========================================
    // DELETE QUESTION
    // ==========================================

    public void deleteQuestion(Long id) {

        if (!questionRepository.existsById(id)) {

            throw new RuntimeException(
                    "Question not found"
            );
        }

        questionRepository.deleteById(id);
    }
}