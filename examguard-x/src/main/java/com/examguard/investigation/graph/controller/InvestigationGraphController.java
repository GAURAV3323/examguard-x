
package com.examguard.investigation.graph.controller;

import com.examguard.investigation.graph.entity.InvestigationNode;
import com.examguard.investigation.graph.service.InvestigationGraphService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investigation/graph")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class InvestigationGraphController {

    private final InvestigationGraphService graphService;

    public InvestigationGraphController(
            InvestigationGraphService graphService
    ) {
        this.graphService = graphService;
    }

    public record EvidenceRequest(
            @NotBlank String evidenceType,
            @NotBlank String referenceId,
            @NotBlank String title,
            String description
    ) {}

    public record RelationshipRequest(
            @NotBlank String sourceReferenceId,
            @NotBlank String targetReferenceId,
            @NotBlank String relationshipType,
            String description
    ) {}

    @PostMapping("/evidence")
    public ResponseEntity<InvestigationNode> createEvidence(
            @Valid @RequestBody EvidenceRequest request
    ) {
        InvestigationNode node = graphService.createEvidence(
                request.evidenceType(),
                request.referenceId(),
                request.title(),
                request.description()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(node);
    }

    @GetMapping("/evidence")
    public ResponseEntity<List<InvestigationNode>> getAllEvidence() {
        return ResponseEntity.ok(graphService.getAllEvidence());
    }

    @GetMapping("/evidence/{id}")
    public ResponseEntity<InvestigationNode> getEvidenceById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                graphService.getEvidenceById(id)
        );
    }

    @GetMapping("/reference/{referenceId}")
    public ResponseEntity<InvestigationNode> getEvidenceByReference(
            @PathVariable String referenceId
    ) {
        return ResponseEntity.ok(
                graphService.getEvidenceByReference(referenceId)
        );
    }

    @GetMapping("/type/{evidenceType}")
    public ResponseEntity<List<InvestigationNode>> getEvidenceByType(
            @PathVariable String evidenceType
    ) {
        return ResponseEntity.ok(
                graphService.getEvidenceByType(evidenceType)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<InvestigationNode>> searchEvidence(
            @RequestParam String title
    ) {
        return ResponseEntity.ok(
                graphService.searchEvidence(title)
        );
    }

    @PostMapping("/relationships")
    public ResponseEntity<InvestigationNode> connectEvidence(
            @Valid @RequestBody RelationshipRequest request
    ) {
        InvestigationNode result = graphService.connectEvidence(
                request.sourceReferenceId(),
                request.targetReferenceId(),
                request.relationshipType(),
                request.description()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @DeleteMapping("/evidence/{id}")
    public ResponseEntity<Void> deleteEvidence(
            @PathVariable Long id
    ) {
        graphService.deleteEvidence(id);
        return ResponseEntity.noContent().build();
    }
}
