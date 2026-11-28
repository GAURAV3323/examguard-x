
package com.examguard.offline.repository;

import com.examguard.offline.entity.WatermarkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatermarkRecordRepository
        extends JpaRepository<WatermarkRecord, Long> {

    Optional<WatermarkRecord> findByWatermarkCode(String watermarkCode);

    List<WatermarkRecord> findByPaperId(Long paperId);

    List<WatermarkRecord> findByStatus(String status);

    boolean existsByWatermarkCode(String watermarkCode);
}
