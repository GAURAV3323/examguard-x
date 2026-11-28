package com.examguard.exam.repository;

import com.examguard.exam.entity.ExamStatus;
import com.examguard.exam.entity.OnlineExam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OnlineExamRepository
        extends JpaRepository<OnlineExam, Long> {

    List<OnlineExam> findByStatus(ExamStatus status);

}


