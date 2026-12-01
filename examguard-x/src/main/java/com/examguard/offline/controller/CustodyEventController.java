
package com.examguard.offline.controller;

import com.examguard.offline.entity.CustodyEvent;
import com.examguard.offline.service.CustodyEventService;
import com.examguard.offline.service.CustodyIntegrityMigrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/custody")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class CustodyEventController {

    private final CustodyEventService custodyEventService;
    private final CustodyIntegrityMigrationService migrationService;

    public CustodyEventController(
            CustodyEventService custodyEventService,
            CustodyIntegrityMigrationService migrationService) {

        this.custodyEventService = custodyEventService;
        this.migrationService = migrationService;
    }

    // Create custody event
    @PostMapping
    public ResponseEntity<CustodyEvent> createEvent(
            @Valid @RequestBody CustodyEvent event) {

        CustodyEvent created =
                custodyEventService.createEvent(event);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Get all custody events
    @GetMapping
    public ResponseEntity<List<CustodyEvent>> getAllEvents() {

        return ResponseEntity.ok(
                custodyEventService.getAllEvents());
    }

    // Get custody event by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustodyEvent> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                custodyEventService.getById(id));
    }

    // Get custody history by watermark record ID
    @GetMapping("/watermark/{watermarkRecordId}")
    public ResponseEntity<List<CustodyEvent>> getByWatermark(
            @PathVariable Long watermarkRecordId) {

        return ResponseEntity.ok(
                custodyEventService.getEventsByWatermark(
                        watermarkRecordId));
    }

    // Get events by event type
    @GetMapping("/type/{eventType}")
    public ResponseEntity<List<CustodyEvent>> getByType(
            @PathVariable String eventType) {

        return ResponseEntity.ok(
                custodyEventService.getEventsByType(eventType));
    }

    // Verify custody hash-chain integrity
    @GetMapping("/verify/{watermarkRecordId}")
    public ResponseEntity<Map<String, Object>> verifyIntegrity(
            @PathVariable Long watermarkRecordId) {

        boolean valid =
                custodyEventService.verifyWatermarkHistory(
                        watermarkRecordId);

        Map<String, Object> response = Map.of(
                "watermarkRecordId", watermarkRecordId,
                "integrityVerified", valid,
                "message", valid
                        ? "Custody history integrity verified"
                        : "Custody history integrity verification failed"
        );

        return ResponseEntity.ok(response);
    }

    // Detailed custody integrity report
    @GetMapping("/report/{watermarkRecordId}")
    public ResponseEntity<Map<String, Object>> getIntegrityReport(
            @PathVariable Long watermarkRecordId) {

        return ResponseEntity.ok(
                custodyEventService.getIntegrityReport(
                        watermarkRecordId));
    }

    // Initialize hashes for legacy custody records
    @PostMapping("/migrate/{watermarkRecordId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> migrateHashes(
            @PathVariable Long watermarkRecordId) {

        int migrated =
                migrationService.initializeHashes(
                        watermarkRecordId);

        Map<String, Object> response = Map.of(
                "watermarkRecordId", watermarkRecordId,
                "migratedEvents", migrated,
                "message", "Custody hashes initialized successfully"
        );

        return ResponseEntity.ok(response);
    }
}
