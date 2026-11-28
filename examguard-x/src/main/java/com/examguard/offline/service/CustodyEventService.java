
package com.examguard.offline.service;

import com.examguard.exception.ResourceNotFoundException;
import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.entity.WatermarkRecord;
import com.examguard.offline.repository.CustodyEventRepository;
import com.examguard.offline.repository.WatermarkRecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CustodyEventService {

    private final CustodyEventRepository custodyEventRepository;
    private final WatermarkRecordRepository watermarkRecordRepository;

    private static final String GENESIS_HASH = "0".repeat(64);

    private static final List<String> LIFECYCLE = List.of(
            "PRINTED",
            "DISPATCHED",
            "RECEIVED",
            "DISTRIBUTED",
            "COLLECTED",
            "SEALED"
    );

    public CustodyEventService(
            CustodyEventRepository custodyEventRepository,
            WatermarkRecordRepository watermarkRecordRepository) {
        this.custodyEventRepository = custodyEventRepository;
        this.watermarkRecordRepository = watermarkRecordRepository;
    }

    @Transactional
    public CustodyEvent createEvent(CustodyEvent event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Custody event is required");
        }

        // Never trust hash values supplied by the client.
        event.setPreviousHash(null);
        event.setEventHash(null);

        if (event.getWatermarkRecordId() == null
                || event.getWatermarkRecordId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid watermark record ID is required");
        }

        WatermarkRecord record = watermarkRecordRepository
                .findById(event.getWatermarkRecordId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Watermark record not found: "
                                + event.getWatermarkRecordId()));

        if (event.getEventType() == null
                || event.getEventType().isBlank()) {
            throw new IllegalArgumentException(
                    "Event type is required");
        }

        String eventType = event.getEventType()
                .trim()
                .toUpperCase(Locale.ROOT);

        validateEventType(eventType);

        List<CustodyEvent> history =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAsc(
                                event.getWatermarkRecordId());

        // Verify the existing chain before making changes.
        if (!history.isEmpty()
                && !verifyWatermarkHistory(
                event.getWatermarkRecordId())) {
            throw new IllegalStateException(
                    "Custody history integrity verification failed. "
                            + "No new event can be added.");
        }

        // Reject repeated event types for this watermark.
        if (custodyEventRepository
                .existsByWatermarkRecordIdAndEventType(
                        event.getWatermarkRecordId(),
                        eventType)) {
            throw new IllegalArgumentException(
                    "Duplicate custody event rejected: " + eventType);
        }

        validateLifecycleOrder(history, eventType);

        event.setEventType(eventType);

        String previousHash = history.isEmpty()
                ? GENESIS_HASH
                : history.get(history.size() - 1).getEventHash();

        if (previousHash == null || previousHash.isBlank()) {
            throw new IllegalStateException(
                    "Previous event hash is missing. "
                            + "Initialize legacy custody hashes first.");
        }

        // Set the previous hash on the server.
        event.setPreviousHash(previousHash);

        // Always use server time for newly created custody events.
        event.setEventTime(LocalDateTime.now());

        // Save first to obtain the database-generated ID.
        CustodyEvent savedEvent =
                custodyEventRepository.saveAndFlush(event);

        // Calculate the hash on the server.
        savedEvent.setEventHash(calculateEventHash(savedEvent));

        CustodyEvent hashedEvent =
                custodyEventRepository.save(savedEvent);

        // Synchronize the watermark's current status.
        record.setStatus(eventType);
        watermarkRecordRepository.save(record);

        return hashedEvent;
    }

    private void validateEventType(String eventType) {
        if (!LIFECYCLE.contains(eventType)) {
            throw new IllegalArgumentException(
                    "Invalid custody event type. Allowed values: "
                            + String.join(", ", LIFECYCLE));
        }
    }

    private void validateLifecycleOrder(
            List<CustodyEvent> history,
            String newEventType) {

        if (history.isEmpty()) {
            if (!"PRINTED".equals(newEventType)) {
                throw new IllegalArgumentException(
                        "First custody event must be PRINTED");
            }
            return;
        }

        CustodyEvent lastEvent = history.get(history.size() - 1);

        int lastIndex = LIFECYCLE.indexOf(lastEvent.getEventType());
        int newIndex = LIFECYCLE.indexOf(newEventType);

        if (lastIndex < 0) {
            throw new IllegalStateException(
                    "Existing custody event has an invalid type");
        }

        if (lastIndex == LIFECYCLE.size() - 1) {
            throw new IllegalArgumentException(
                    "Custody lifecycle is already complete: SEALED");
        }

        String expectedEvent = LIFECYCLE.get(lastIndex + 1);

        if (newIndex != lastIndex + 1) {
            throw new IllegalArgumentException(
                    "Invalid custody sequence. Expected: "
                            + expectedEvent);
        }
    }

    public String calculateEventHash(CustodyEvent event) {

        String data = String.join("|",
                value(event.getId()),
                value(event.getWatermarkRecordId()),
                value(event.getEventType()),
                value(event.getPerformedBy()),
                value(event.getLocation()),
                value(event.getRemarks()),
                value(event.getEventTime()),
                value(event.getPreviousHash())
        );

        try {
            byte[] hash = MessageDigest
                    .getInstance("SHA-256")
                    .digest(data.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable", e);
        }
    }

    @Transactional(readOnly = true)
    public boolean verifyWatermarkHistory(Long watermarkRecordId) {

        if (watermarkRecordId == null || watermarkRecordId <= 0) {
            throw new IllegalArgumentException(
                    "A valid watermark record ID is required");
        }

        List<CustodyEvent> history =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAsc(
                                watermarkRecordId);

        if (history.isEmpty()) {
            return false;
        }

        String expectedPreviousHash = GENESIS_HASH;

        for (CustodyEvent event : history) {

            if (event.getId() == null
                    || event.getEventTime() == null
                    || event.getPreviousHash() == null
                    || event.getEventHash() == null) {
                return false;
            }

            if (!expectedPreviousHash.equals(event.getPreviousHash())) {
                return false;
            }

            String calculatedHash = calculateEventHash(event);

            if (!calculatedHash.equals(event.getEventHash())) {
                return false;
            }

            expectedPreviousHash = event.getEventHash();
        }

        return true;
    }

    // Generate a read-only custody integrity report.
    @Transactional(readOnly = true)
    public Map<String, Object> getIntegrityReport(
            Long watermarkRecordId) {

        if (watermarkRecordId == null || watermarkRecordId <= 0) {
            throw new IllegalArgumentException(
                    "A valid watermark record ID is required");
        }

        WatermarkRecord record = watermarkRecordRepository
                .findById(watermarkRecordId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Watermark record not found: "
                                + watermarkRecordId));

        List<CustodyEvent> history =
                custodyEventRepository
                        .findByWatermarkRecordIdOrderByEventTimeAsc(
                                watermarkRecordId);

        boolean integrityVerified =
                !history.isEmpty()
                        && verifyWatermarkHistory(watermarkRecordId);

        List<String> eventTypes = new ArrayList<>();

        for (CustodyEvent event : history) {
            eventTypes.add(event.getEventType());
        }

        Map<String, Object> report = new LinkedHashMap<>();

        report.put("watermarkRecordId", watermarkRecordId);
        report.put("currentStatus", record.getStatus());
        report.put("eventCount", history.size());
        report.put("eventTypes", eventTypes);
        report.put("integrityVerified", integrityVerified);

        report.put("firstEventTime",
                history.isEmpty() ? null : history.get(0).getEventTime());

        report.put("lastEventTime",
                history.isEmpty() ? null
                        : history.get(history.size() - 1).getEventTime());

        report.put("message",
                history.isEmpty()
                        ? "No custody history exists for this watermark"
                        : integrityVerified
                          ? "Custody history integrity verified"
                          : "WARNING: Custody history integrity verification failed");

        return report;
    }

    public CustodyEvent getById(Long id) {
        return custodyEventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Custody event not found: " + id));
    }

    public List<CustodyEvent> getAllEvents() {
        return custodyEventRepository.findAll();
    }

    public List<CustodyEvent> getEventsByWatermark(
            Long watermarkRecordId) {
        return custodyEventRepository
                .findByWatermarkRecordIdOrderByEventTimeAsc(
                        watermarkRecordId);
    }

    public List<CustodyEvent> getEventsByType(String eventType) {

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "Event type is required");
        }

        return custodyEventRepository.findByEventType(
                eventType.trim().toUpperCase(Locale.ROOT));
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }
}
