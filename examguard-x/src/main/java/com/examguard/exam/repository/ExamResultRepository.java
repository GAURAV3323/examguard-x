
package com.examguard.exam.repository;

import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.entity.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    Optional<ExamResult> findByAttempt(ExamAttempt attempt);

    Optional<ExamResult> findByAttemptId(Long attemptId);
}
