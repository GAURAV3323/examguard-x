
package com.examguard.offline.service;

import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.repository.CustodyEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustodyIntegrityMigrationService {

    private static final String GENESIS_HASH = "0".repeat(64);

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

        if (watermarkRecordId == null || watermarkRecordId <= 0) {
            throw new IllegalArgumentException(
                    "Valid watermark record ID is required.");
        }

        List<CustodyEvent> events =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAscIdAsc(
                                watermarkRecordId);

        if (events.isEmpty()) {
            throw new IllegalArgumentException(
                    "No custody events found for watermark record "
                            + watermarkRecordId);
        }

        // Never overwrite an existing or partially initialized chain.
        boolean alreadyInitialized = events.stream()
                .anyMatch(event ->
                        event.getEventHash() != null
                                || event.getPreviousHash() != null);

        if (alreadyInitialized) {
            throw new IllegalStateException(
                    "Hashes already exist. Migration blocked to protect "
                            + "existing custody history.");
        }

        String previousHash = GENESIS_HASH;

        for (CustodyEvent event : events) {

            event.setPreviousHash(previousHash);

            String currentHash =
                    custodyEventService.calculateEventHash(event);

            event.setEventHash(currentHash);

            previousHash = currentHash;
        }

        custodyEventRepository.saveAllAndFlush(events);

        return events.size();
    }
}
