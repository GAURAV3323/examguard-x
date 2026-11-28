package com.examguard.exam.service;

import com.examguard.exam.entity.ExamStatus;
import com.examguard.exam.entity.OnlineExam;
import com.examguard.exam.repository.OnlineExamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OnlineExamService {

    private final OnlineExamRepository onlineExamRepository;

    public OnlineExamService(
            OnlineExamRepository onlineExamRepository) {

        this.onlineExamRepository = onlineExamRepository;
    }

    // ==========================================
    // CREATE EXAM
    // ==========================================

    public OnlineExam createExam(OnlineExam exam) {

        if (exam.getStartTime() == null) {
            throw new RuntimeException(
                    "Exam start time is required"
            );
        }

        if (exam.getEndTime() == null) {
            throw new RuntimeException(
                    "Exam end time is required"
            );
        }

        if (exam.getDurationMinutes() == null
                || exam.getDurationMinutes() <= 0) {

            throw new RuntimeException(
                    "Exam duration must be greater than 0"
            );
        }

        if (exam.getTotalQuestions() == null
                || exam.getTotalQuestions() <= 0) {

            throw new RuntimeException(
                    "Total questions must be greater than 0"
            );
        }

        if (!exam.getEndTime()
                .isAfter(exam.getStartTime())) {

            throw new RuntimeException(
                    "Exam end time must be after start time"
            );
        }

        exam.setStatus(ExamStatus.SCHEDULED);

        return onlineExamRepository.save(exam);
    }

    // ==========================================
    // GET ALL EXAMS
    // ==========================================

    public List<OnlineExam> getAllExams() {

        return onlineExamRepository.findAll();
    }

    // ==========================================
    // GET EXAM BY ID
    // ==========================================

    public OnlineExam getExamById(Long id) {

        return onlineExamRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Online exam not found"
                        ));
    }

    // ==========================================
    // GET EXAMS BY STATUS
    // ==========================================

    public List<OnlineExam> getExamsByStatus(
            ExamStatus status) {

        return onlineExamRepository
                .findByStatus(status);
    }

    // ==========================================
    // START EXAM
    // ==========================================

    public OnlineExam startExam(Long id) {

        OnlineExam exam = getExamById(id);

        if (exam.getStatus()
                != ExamStatus.SCHEDULED) {

            throw new RuntimeException(
                    "Only SCHEDULED exams can be started"
            );
        }

        exam.setStatus(ExamStatus.LIVE);

        return onlineExamRepository.save(exam);
    }

    // ==========================================
    // COMPLETE EXAM
    // ==========================================

    public OnlineExam completeExam(Long id) {

        OnlineExam exam = getExamById(id);

        if (exam.getStatus()
                != ExamStatus.LIVE) {

            throw new RuntimeException(
                    "Only LIVE exams can be completed"
            );
        }

        exam.setStatus(ExamStatus.COMPLETED);

        return onlineExamRepository.save(exam);
    }

    // ==========================================
    // CANCEL EXAM
    // ==========================================

    public OnlineExam cancelExam(Long id) {

        OnlineExam exam = getExamById(id);

        if (exam.getStatus()
                == ExamStatus.COMPLETED) {

            throw new RuntimeException(
                    "Completed exams cannot be cancelled"
            );
        }

        exam.setStatus(ExamStatus.CANCELLED);

        return onlineExamRepository.save(exam);
    }
}
