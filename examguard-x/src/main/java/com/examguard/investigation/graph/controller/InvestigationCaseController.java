
package com.examguard.investigation.graph.controller;

import com.examguard.investigation.graph.entity.InvestigationCase;
import com.examguard.investigation.graph.service.InvestigationCaseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investigation/cases")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class InvestigationCaseController {

    private final InvestigationCaseService caseService;

    public InvestigationCaseController(
            InvestigationCaseService caseService
    ) {
        this.caseService = caseService;
    }

    // Create investigation case
    @PostMapping
    public ResponseEntity<InvestigationCase> createCase(
            @RequestBody InvestigationCase investigationCase
    ) {
        InvestigationCase savedCase =
                caseService.createCase(investigationCase);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCase);
    }

    // Get all cases
    @GetMapping
    public ResponseEntity<List<InvestigationCase>> getAllCases() {
        return ResponseEntity.ok(caseService.getAllCases());
    }

    // Get case by ID
    @GetMapping("/{id}")
    public ResponseEntity<InvestigationCase> getCaseById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(caseService.getCaseById(id));
    }

    // Get case by case number
    @GetMapping("/number/{caseNumber}")
    public ResponseEntity<InvestigationCase> getCaseByNumber(
            @PathVariable String caseNumber
    ) {
        return ResponseEntity.ok(
                caseService.getCaseByNumber(caseNumber)
        );
    }

    // Filter cases by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<InvestigationCase>> getCasesByStatus(
            @PathVariable String status
    ) {
        return ResponseEntity.ok(
                caseService.getCasesByStatus(status.toUpperCase())
        );
    }

    // Filter cases by priority
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<InvestigationCase>> getCasesByPriority(
            @PathVariable String priority
    ) {
        return ResponseEntity.ok(
                caseService.getCasesByPriority(priority.toUpperCase())
        );
    }

    // Update case status
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvestigationCase> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request
    ) {
        return ResponseEntity.ok(
                caseService.updateStatus(id, request.get("status"))
        );
    }

    // Assign investigator
    @PatchMapping("/{id}/assign")
    public ResponseEntity<InvestigationCase> assignCase(
            @PathVariable Long id,
            @RequestBody Map<String, String> request
    ) {
        return ResponseEntity.ok(
                caseService.assignCase(id, request.get("assignedTo"))
        );
    }

    // Delete case
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCase(
            @PathVariable Long id
    ) {
        caseService.deleteCase(id);
        return ResponseEntity.noContent().build();
    }
}
