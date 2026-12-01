
package com.examguard.exam.repository;

import com.examguard.exam.entity.ExamActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamActivityRepository
        extends JpaRepository<ExamActivity, Long> {

    List<ExamActivity> findByExamAttemptId(Long examAttemptId);

    List<ExamActivity> findByStudentId(String studentId);

    List<ExamActivity> findByExamAttemptIdOrderByRecordedAtAsc(
            Long examAttemptId
    );
}
