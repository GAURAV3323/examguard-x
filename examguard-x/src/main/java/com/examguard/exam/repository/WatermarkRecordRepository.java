
package com.examguard.exam.repository;

import com.examguard.exam.entity.WatermarkRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatermarkRecordRepository
        extends JpaRepository<WatermarkRecord, Long> {

    Optional<WatermarkRecord> findByWatermarkCode(String watermarkCode);

    List<WatermarkRecord> findByPrintRecordId(Long printRecordId);
}
