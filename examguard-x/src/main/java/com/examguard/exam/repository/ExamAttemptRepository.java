package com.examguard.exam.repository;
import com.examguard.exam.entity.AttemptStatus;
import com.examguard.exam.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByStudentId(Long studentId);

    List<ExamAttempt> findByExamId(Long examId);

    Optional<ExamAttempt> findByStudentIdAndExamId(
            Long studentId,
            Long examId
    );

    List<ExamAttempt> findByStatus(
            AttemptStatus status
    );
}

