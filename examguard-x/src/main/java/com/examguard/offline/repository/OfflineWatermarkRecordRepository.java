
package com.examguard.offline.repository;

import com.examguard.offline.entity.WatermarkRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfflineWatermarkRecordRepository
        extends JpaRepository<WatermarkRecord, Long> {

    Optional<WatermarkRecord> findByWatermarkCode(String watermarkCode);

    List<WatermarkRecord> findByPaperId(Long paperId);
}
