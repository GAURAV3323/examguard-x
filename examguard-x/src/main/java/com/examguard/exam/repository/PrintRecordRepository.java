
package com.examguard.exam.repository;

import com.examguard.exam.entity.PrintRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrintRecordRepository extends JpaRepository<PrintRecord, Long> {

    List<PrintRecord> findByExamId(Long examId);

    List<PrintRecord> findByAuthorizedBy(Long authorizedBy);

    List<PrintRecord> findByStatus(String status);
}
