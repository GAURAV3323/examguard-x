
package com.examguard.offline.controller;

import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.service.CustodyEventService;
import com.examguard.offline.service.CustodyIntegrityMigrationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/custody")
public class CustodyEventController {

    private final CustodyEventService custodyEventService;
    private final CustodyIntegrityMigrationService migrationService;

    public CustodyEventController(
            CustodyEventService custodyEventService,
            CustodyIntegrityMigrationService migrationService) {

        this.custodyEventService = custodyEventService;
        this.migrationService = migrationService;
    }

    // Create a custody event with request validation
    @PostMapping
    public ResponseEntity<CustodyEvent> createEvent(
            @Valid @RequestBody CustodyEvent event) {

        CustodyEvent savedEvent =
                custodyEventService.createEvent(event);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedEvent);
    }

    // Get all custody events
    @GetMapping
    public ResponseEntity<List<CustodyEvent>> getAllEvents() {
        return ResponseEntity.ok(
                custodyEventService.getAllEvents());
    }

    // Get a custody event by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustodyEvent> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                custodyEventService.getById(id));
    }

    // Get custody history for a watermark record
    @GetMapping("/watermark/{watermarkRecordId}")
    public ResponseEntity<List<CustodyEvent>> getByWatermark(
            @PathVariable Long watermarkRecordId) {

        return ResponseEntity.ok(
                custodyEventService.getEventsByWatermark(
                        watermarkRecordId));
    }

    // Get custody events by type
    @GetMapping("/type/{eventType}")
    public ResponseEntity<List<CustodyEvent>> getByType(
            @PathVariable String eventType) {

        return ResponseEntity.ok(
                custodyEventService.getEventsByType(eventType));
    }

    // Verify the SHA-256 custody hash chain
    @GetMapping("/verify/{watermarkRecordId}")
    public ResponseEntity<Map<String, Object>> verifyHistory(
            @PathVariable Long watermarkRecordId) {

        boolean valid =
                custodyEventService.verifyWatermarkHistory(
                        watermarkRecordId);

        Map<String, Object> result = Map.of(
                "watermarkRecordId", watermarkRecordId,
                "integrityVerified", valid,
                "message", valid
                        ? "Custody history integrity verified"
                        : "Custody history is empty or integrity verification failed"
        );

        return ResponseEntity.ok(result);
    }

    // Get a detailed custody integrity report
    @GetMapping("/report/{watermarkRecordId}")
    public ResponseEntity<Map<String, Object>> getIntegrityReport(
            @PathVariable Long watermarkRecordId) {

        return ResponseEntity.ok(
                custodyEventService.getIntegrityReport(
                        watermarkRecordId));
    }

    // Initialize hashes for legacy custody events
    @PostMapping("/migrate/{watermarkRecordId}")
    public ResponseEntity<Map<String, Object>> migrateHashes(
            @PathVariable Long watermarkRecordId) {

        int migratedCount =
                migrationService.initializeHashes(
                        watermarkRecordId);

        return ResponseEntity.ok(Map.of(
                "watermarkRecordId", watermarkRecordId,
                "migratedEvents", migratedCount,
                "message", "Custody hashes initialized"
        ));
    }
}
