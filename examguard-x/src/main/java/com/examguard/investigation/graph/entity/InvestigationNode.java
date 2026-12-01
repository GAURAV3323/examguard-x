package com.examguard.investigation.graph.entity;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import org.springframework.data.neo4j.core.schema.Relationship.Direction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Node("InvestigationEvidence")
public class InvestigationNode {

    @Id
    @GeneratedValue
    private Long id;

    private String evidenceType;
    private String referenceId;
    private String title;
    private String description;
    private LocalDateTime createdAt;

    @Relationship(
            type = "CONNECTED_TO",
            direction = Direction.OUTGOING
    )
    private List<EvidenceRelationship> relationships = new ArrayList<>();

    public InvestigationNode() {
    }

    public InvestigationNode(
            String evidenceType,
            String referenceId,
            String title,
            String description
    ) {
        this.evidenceType = evidenceType;
        this.referenceId = referenceId;
        this.title = title;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(String evidenceType) {
        this.evidenceType = evidenceType;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<EvidenceRelationship> getRelationships() {
        return relationships;
    }

    public void setRelationships(List<EvidenceRelationship> relationships) {
        this.relationships = relationships;
    }
}