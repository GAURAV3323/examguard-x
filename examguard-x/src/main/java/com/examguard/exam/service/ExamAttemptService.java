
package com.examguard.exam.service;

import com.examguard.exam.entity.AttemptStatus;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.OnlineExam;
import com.examguard.exam.repository.ExamAttemptRepository;
import com.examguard.exam.repository.OnlineExamRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final OnlineExamRepository onlineExamRepository;

    public ExamAttemptService(
            ExamAttemptRepository examAttemptRepository,
            OnlineExamRepository onlineExamRepository) {

        this.examAttemptRepository = examAttemptRepository;
        this.onlineExamRepository = onlineExamRepository;
    }

    // START EXAM ATTEMPT
    public ExamAttempt startAttempt(
            Long examId,
            Long studentId,
            String studentEmail) {

        OnlineExam exam = onlineExamRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Online exam not found"));

        LocalDateTime now = LocalDateTime.now();

        if (exam.getStartTime() == null || exam.getEndTime() == null) {
            throw new RuntimeException("Exam schedule is not configured");
        }

        if (now.isBefore(exam.getStartTime())) {
            throw new RuntimeException("This examination has not started yet");
        }

        if (now.isAfter(exam.getEndTime())) {
            throw new RuntimeException("This examination has already ended");
        }

        if (exam.getStatus() == null ||
                !"LIVE".equals(exam.getStatus().name())) {
            throw new RuntimeException("This examination is not live");
        }

        ExamAttempt existingAttempt =
                examAttemptRepository
                        .findByStudentIdAndExamId(studentId, examId)
                        .orElse(null);

        if (existingAttempt != null &&
                existingAttempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "You already have an active attempt for this exam");
        }

        ExamAttempt attempt = new ExamAttempt();
        attempt.setStudentId(studentId);
        attempt.setStudentEmail(studentEmail);
        attempt.setExam(exam);
        attempt.setStatus(AttemptStatus.IN_PROGRESS);

        return examAttemptRepository.save(attempt);
    }

    // GET ATTEMPT
    @Transactional(readOnly = true)
    public ExamAttempt getAttempt(Long id) {

        return examAttemptRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Exam attempt not found"));
    }

    // GET STUDENT ATTEMPTS
    @Transactional(readOnly = true)
    public List<ExamAttempt> getStudentAttempts(Long studentId) {

        return examAttemptRepository.findByStudentId(studentId);
    }

    // GET EXAM ATTEMPTS
    @Transactional(readOnly = true)
    public List<ExamAttempt> getExamAttempts(Long examId) {

        return examAttemptRepository.findByExamId(examId);
    }

    // SUBMIT ATTEMPT
    public ExamAttempt submitAttempt(Long id, Integer score) {

        ExamAttempt attempt = getAttempt(id);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "Only an active attempt can be submitted");
        }

        if (score != null && score < 0) {
            throw new RuntimeException("Score cannot be negative");
        }

        attempt.setScore(score);
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(LocalDateTime.now());

        return examAttemptRepository.save(attempt);
    }

    // AUTO SUBMIT
    public ExamAttempt autoSubmitAttempt(Long id, Integer score) {

        ExamAttempt attempt = getAttempt(id);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "Only an active attempt can be auto-submitted");
        }

        if (score != null && score < 0) {
            throw new RuntimeException("Score cannot be negative");
        }

        attempt.setScore(score);
        attempt.setStatus(AttemptStatus.AUTO_SUBMITTED);
        attempt.setSubmittedAt(LocalDateTime.now());

        return examAttemptRepository.save(attempt);
    }

    // TERMINATE ATTEMPT
    public ExamAttempt terminateAttempt(Long id) {

        ExamAttempt attempt = getAttempt(id);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException(
                    "Only an active attempt can be terminated");
        }

        attempt.setStatus(AttemptStatus.TERMINATED);
        attempt.setSubmittedAt(LocalDateTime.now());

        return examAttemptRepository.save(attempt);
    }
}
