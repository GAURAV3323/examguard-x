
package com.examguard.exam.service;

import com.examguard.exam.entity.AttemptStatus;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.ExamResult;
import com.examguard.exam.entity.StudentAnswer;
import com.examguard.exam.repository.ExamAttemptRepository;
import com.examguard.exam.repository.ExamResultRepository;
import com.examguard.exam.repository.StudentAnswerRepository;
import com.examguard.question.entity.Question;
import com.examguard.question.repository.QuestionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExamResultService {

    private final ExamResultRepository examResultRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final QuestionRepository questionRepository;

    public ExamResultService(
            ExamResultRepository examResultRepository,
            ExamAttemptRepository examAttemptRepository,
            StudentAnswerRepository studentAnswerRepository,
            QuestionRepository questionRepository) {

        this.examResultRepository = examResultRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.studentAnswerRepository = studentAnswerRepository;
        this.questionRepository = questionRepository;
    }

    // GENERATE RESULT
    public ExamResult generateResult(Long attemptId) {

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new RuntimeException("Exam attempt not found"));

        if (attempt.getStatus() != AttemptStatus.SUBMITTED &&
                attempt.getStatus() != AttemptStatus.AUTO_SUBMITTED) {

            throw new RuntimeException(
                    "Result can only be generated after submission");
        }

        List<StudentAnswer> answers =
                studentAnswerRepository.findByAttemptId(attemptId);

        List<Question> questions =
                questionRepository.findByExam(attempt.getExam());

        int totalQuestions = questions.size();

        int attemptedQuestions = (int) answers.stream()
                .filter(answer ->
                        answer.getSelectedAnswer() != null &&
                                !answer.getSelectedAnswer().isBlank())
                .count();

        int correctAnswers = (int) answers.stream()
                .filter(answer ->
                        Boolean.TRUE.equals(answer.getCorrect()))
                .count();

        int wrongAnswers = attemptedQuestions - correctAnswers;

        int totalMarks = questions.stream()
                .mapToInt(question ->
                        question.getMarks() == null
                                ? 0
                                : question.getMarks())
                .sum();

        int obtainedMarks = answers.stream()
                .mapToInt(answer ->
                        answer.getMarksObtained() == null
                                ? 0
                                : answer.getMarksObtained())
                .sum();

        double percentage = totalMarks == 0
                ? 0.0
                : ((double) obtainedMarks / totalMarks) * 100;

        ExamResult result = examResultRepository
                .findByAttemptId(attemptId)
                .orElse(new ExamResult());

        result.setAttempt(attempt);
        result.setTotalQuestions(totalQuestions);
        result.setAttemptedQuestions(attemptedQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setWrongAnswers(wrongAnswers);
        result.setTotalMarks(totalMarks);
        result.setObtainedMarks(obtainedMarks);
        result.setPercentage(percentage);

        return examResultRepository.save(result);
    }

    // GET RESULT
    @Transactional(readOnly = true)
    public ExamResult getResult(Long attemptId) {

        if (!examAttemptRepository.existsById(attemptId)) {
            throw new RuntimeException("Exam attempt not found");
        }

        return examResultRepository.findByAttemptId(attemptId)
                .orElseThrow(() ->
                        new RuntimeException("Result not generated yet"));
    }
}
