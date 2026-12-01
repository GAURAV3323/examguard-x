
package com.examguard.offline.repository;

import com.examguard.offline.entity.CustodyEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustodyEventRepository
        extends JpaRepository<CustodyEvent, Long> {

    List<CustodyEvent> findByWatermarkRecordIdOrderByEventTimeAscIdAsc(
            Long watermarkRecordId
    );

    List<CustodyEvent> findByEventType(String eventType);

    boolean existsByWatermarkRecordIdAndEventType(
            Long watermarkRecordId,
            String eventType
    );
}
