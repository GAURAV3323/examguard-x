
package com.examguard.offline.service;

import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.repository.CustodyEventRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
public class CustodyIntegrityService {

    private final CustodyEventRepository custodyEventRepository;

    public CustodyIntegrityService(
            CustodyEventRepository custodyEventRepository) {
        this.custodyEventRepository = custodyEventRepository;
    }

    public String calculateEventHash(CustodyEvent event) {
        String data = String.join("|",
                value(event.getId()),
                value(event.getWatermarkRecordId()),
                value(event.getEventType()),
                value(event.getPerformedBy()),
                value(event.getLocation()),
                value(event.getRemarks()),
                value(event.getEventTime())
        );

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable", e);
        }
    }

    public boolean verifyEvent(Long eventId, String expectedHash) {
        CustodyEvent event = custodyEventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Custody event not found: " + eventId));

        return calculateEventHash(event).equalsIgnoreCase(expectedHash);
    }

    public boolean verifyWatermarkHistory(Long watermarkRecordId) {
        List<CustodyEvent> events =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAscIdAsc(
                                watermarkRecordId);

        // An empty history cannot establish integrity.
        if (events.isEmpty()) {
            return false;
        }

        // This checks the current event sequence.
        // Hashes must be stored separately to detect historical edits.
        for (CustodyEvent event : events) {
            if (event.getId() == null
                    || event.getEventType() == null
                    || event.getEventTime() == null) {
                return false;
            }
        }

        return true;
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }
}
