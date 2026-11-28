package com.examguard.exam.service;

import com.examguard.exam.dto.AnswerRequest;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.repository.ExamAttemptRepository;
import com.examguard.exam.repository.StudentAnswerRepository;
import com.examguard.question.entity.Question;
import com.examguard.question.repository.QuestionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentAnswerService {

    private final StudentAnswerRepository studentAnswerRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final QuestionRepository questionRepository;

    public StudentAnswerService(
            StudentAnswerRepository studentAnswerRepository,
            ExamAttemptRepository examAttemptRepository,
            QuestionRepository questionRepository) {

        this.studentAnswerRepository = studentAnswerRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.questionRepository = questionRepository;
    }

    // ==========================================
    // SUBMIT ANSWER
    // ==========================================

    public StudentAnswer submitAnswer(
            Long attemptId,
            AnswerRequest request) {

        ExamAttempt attempt =
                examAttemptRepository.findById(attemptId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Exam attempt not found"
                                ));

        Question question =
                questionRepository.findById(
                        request.getQuestionId()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Question not found"
                        ));

        StudentAnswer answer =
                studentAnswerRepository
                        .findByAttemptIdAndQuestionId(
                                attemptId,
                                request.getQuestionId()
                        )
                        .orElse(new StudentAnswer());

        answer.setAttempt(attempt);
        answer.setQuestion(question);
        answer.setSelectedAnswer(
                request.getSelectedAnswer()
        );

        // ==========================================
        // AUTO SCORING
        // ==========================================

        boolean correct =
                question.getCorrectAnswer()
                        .equalsIgnoreCase(
                                request.getSelectedAnswer()
                        );

        answer.setCorrect(correct);

        if (correct) {
            answer.setMarksObtained(
                    question.getMarks()
            );
        } else {
            answer.setMarksObtained(0);
        }

        return studentAnswerRepository.save(answer);
    }

    // ==========================================
    // GET ATTEMPT ANSWERS
    // ==========================================

    public List<StudentAnswer> getAttemptAnswers(
            Long attemptId) {

        if (!examAttemptRepository.existsById(attemptId)) {
            throw new RuntimeException(
                    "Exam attempt not found"
            );
        }

        return studentAnswerRepository
                .findByAttemptId(attemptId);
    }

    // ==========================================
    // CALCULATE SCORE
    // ==========================================

    public int calculateScore(Long attemptId) {

        List<StudentAnswer> answers =
                studentAnswerRepository
                        .findByAttemptId(attemptId);

        return answers.stream()
                .mapToInt(StudentAnswer::getMarksObtained)
                .sum();
    }
}