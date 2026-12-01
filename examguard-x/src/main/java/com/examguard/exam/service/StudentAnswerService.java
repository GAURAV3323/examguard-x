
package com.examguard.exam.service;

import com.examguard.exam.dto.AnswerRequest;
import com.examguard.exam.entity.AttemptStatus;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.repository.ExamAttemptRepository;
import com.examguard.exam.repository.StudentAnswerRepository;
import com.examguard.question.entity.Question;
import com.examguard.question.repository.QuestionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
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

    // SUBMIT OR UPDATE ANSWER
    public StudentAnswer submitAnswer(
            Long attemptId,
            AnswerRequest request) {

        if (request == null || request.getQuestionId() == null) {
            throw new RuntimeException("Question ID is required");
        }

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new RuntimeException("Exam attempt not found"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "Answers can only be submitted during an active attempt");
        }

        Question question = questionRepository.findById(
                request.getQuestionId()
        ).orElseThrow(() ->
                new RuntimeException("Question not found"));

        StudentAnswer answer = studentAnswerRepository
                .findByAttemptIdAndQuestionId(
                        attemptId,
                        request.getQuestionId()
                )
                .orElse(new StudentAnswer());

        answer.setAttempt(attempt);
        answer.setQuestion(question);

        String selectedAnswer = request.getSelectedAnswer();
        answer.setSelectedAnswer(selectedAnswer);

        String correctAnswer = question.getCorrectAnswer();

        boolean correct = selectedAnswer != null
                && correctAnswer != null
                && correctAnswer.trim().equalsIgnoreCase(
                selectedAnswer.trim());

        answer.setCorrect(correct);

        answer.setMarksObtained(
                correct && question.getMarks() != null
                        ? question.getMarks()
                        : 0
        );

        return studentAnswerRepository.save(answer);
    }

    // GET ATTEMPT ANSWERS
    @Transactional(readOnly = true)
    public List<StudentAnswer> getAttemptAnswers(Long attemptId) {

        if (!examAttemptRepository.existsById(attemptId)) {
            throw new RuntimeException("Exam attempt not found");
        }

        return studentAnswerRepository.findByAttemptId(attemptId);
    }

    // CALCULATE SCORE
    @Transactional(readOnly = true)
    public int calculateScore(Long attemptId) {

        if (!examAttemptRepository.existsById(attemptId)) {
            throw new RuntimeException("Exam attempt not found");
        }

        List<StudentAnswer> answers =
                studentAnswerRepository.findByAttemptId(attemptId);

        return answers.stream()
                .mapToInt(answer ->
                        answer.getMarksObtained() == null
                                ? 0
                                : answer.getMarksObtained())
                .sum();
    }
}
