
package com.examguard.offline.service;

import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.repository.CustodyEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustodyIntegrityMigrationService {

    private final CustodyEventRepository custodyEventRepository;
    private final CustodyEventService custodyEventService;

    public CustodyIntegrityMigrationService(
            CustodyEventRepository custodyEventRepository,
            CustodyEventService custodyEventService) {
        this.custodyEventRepository = custodyEventRepository;
        this.custodyEventService = custodyEventService;
    }

    @Transactional
    public int initializeHashes(Long watermarkRecordId) {

        List<CustodyEvent> events =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAsc(
                                watermarkRecordId);

        if (events.isEmpty()) {
            throw new IllegalArgumentException(
                    "No custody events found for watermark record "
                            + watermarkRecordId);
        }

        // Do not overwrite an existing hash chain.
        boolean alreadyInitialized = events.stream()
                .anyMatch(event -> event.getEventHash() != null
                        || event.getPreviousHash() != null);

        if (alreadyInitialized) {
            throw new IllegalStateException(
                    "Some hashes already exist. Automatic migration "
                            + "is blocked to avoid overwriting history.");
        }

        String previousHash = "0".repeat(64);

        for (CustodyEvent event : events) {

            event.setPreviousHash(previousHash);

            String currentHash =
                    custodyEventService.calculateEventHash(event);

            event.setEventHash(currentHash);

            previousHash = currentHash;
        }

        custodyEventRepository.saveAll(events);

        return events.size();
    }
}
