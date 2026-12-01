
package com.examguard.investigation.graph.service;

import com.examguard.investigation.graph.entity.EvidenceRelationship;
import com.examguard.investigation.graph.entity.InvestigationNode;
import com.examguard.investigation.graph.repository.InvestigationNodeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InvestigationGraphService {

    private final InvestigationNodeRepository repository;

    public InvestigationGraphService(
            InvestigationNodeRepository repository
    ) {
        this.repository = repository;
    }

    // Create new investigation evidence
    public InvestigationNode createEvidence(
            String evidenceType,
            String referenceId,
            String title,
            String description
    ) {
        if (evidenceType == null || evidenceType.isBlank()) {
            throw new IllegalArgumentException(
                    "Evidence type is required"
            );
        }

        if (referenceId == null || referenceId.isBlank()) {
            throw new IllegalArgumentException(
                    "Reference ID is required"
            );
        }

        if (repository.findByReferenceId(referenceId).isPresent()) {
            throw new IllegalArgumentException(
                    "Evidence with this reference ID already exists"
            );
        }

        InvestigationNode node = new InvestigationNode(
                evidenceType,
                referenceId,
                title,
                description
        );

        return repository.save(node);
    }

    // Get all investigation evidence
    @Transactional(readOnly = true)
    public List<InvestigationNode> getAllEvidence() {
        return repository.findAll();
    }

    // Get evidence by database ID
    @Transactional(readOnly = true)
    public InvestigationNode getEvidenceById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Investigation evidence not found: " + id
                ));
    }

    // Get evidence by reference ID
    @Transactional(readOnly = true)
    public InvestigationNode getEvidenceByReference(
            String referenceId
    ) {
        return repository.findByReferenceId(referenceId)
                .orElseThrow(() -> new RuntimeException(
                        "Investigation evidence not found: " + referenceId
                ));
    }

    // Get evidence by type
    @Transactional(readOnly = true)
    public List<InvestigationNode> getEvidenceByType(
            String evidenceType
    ) {
        return repository.findByEvidenceType(evidenceType);
    }

    // Search evidence by title
    @Transactional(readOnly = true)
    public List<InvestigationNode> searchEvidence(String title) {
        return repository.findByTitleContainingIgnoreCase(title);
    }

    // Connect two evidence nodes in Neo4j
    public InvestigationNode connectEvidence(
            String sourceReferenceId,
            String targetReferenceId,
            String relationshipType,
            String description
    ) {
        if (sourceReferenceId == null || sourceReferenceId.isBlank()
                || targetReferenceId == null || targetReferenceId.isBlank()) {
            throw new IllegalArgumentException(
                    "Both source and target reference IDs are required"
            );
        }

        if (relationshipType == null || relationshipType.isBlank()) {
            throw new IllegalArgumentException(
                    "Relationship type is required"
            );
        }

        InvestigationNode source = getEvidenceByReference(
                sourceReferenceId
        );

        InvestigationNode target = getEvidenceByReference(
                targetReferenceId
        );

        if (source.getId().equals(target.getId())) {
            throw new IllegalArgumentException(
                    "Evidence cannot be connected to itself"
            );
        }

        boolean alreadyConnected = source.getRelationships().stream()
                .anyMatch(relationship ->
                        relationship.getTarget() != null
                                && relationship.getTarget().getId() != null
                                && relationship.getTarget().getId()
                                .equals(target.getId())
                                && relationshipType.equalsIgnoreCase(
                                relationship.getRelationshipType()
                        )
                );

        if (alreadyConnected) {
            throw new IllegalArgumentException(
                    "This evidence relationship already exists"
            );
        }

        EvidenceRelationship relationship = new EvidenceRelationship(
                relationshipType,
                description,
                target
        );

        source.getRelationships().add(relationship);

        return repository.save(source);
    }

    // Delete investigation evidence
    public void deleteEvidence(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException(
                    "Investigation evidence not found: " + id
            );
        }

        repository.deleteById(id);
    }
}
