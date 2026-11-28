package com.examguard.question.repository;

import com.examguard.exam.entity.OnlineExam;
import com.examguard.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question> findByExam(OnlineExam exam);

}