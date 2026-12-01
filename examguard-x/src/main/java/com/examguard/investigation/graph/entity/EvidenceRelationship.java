package com.examguard.investigation.graph.entity;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

@RelationshipProperties
public class EvidenceRelationship {

    @Id
    @GeneratedValue
    private Long id;

    private String relationshipType;

    private String description;

    @TargetNode
    private InvestigationNode target;

    public EvidenceRelationship() {
    }

    public EvidenceRelationship(
            String relationshipType,
            String description,
            InvestigationNode target
    ) {
        this.relationshipType = relationshipType;
        this.description = description;
        this.target = target;
    }

    public Long getId() {
        return id;
    }

    public String getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public InvestigationNode getTarget() {
        return target;
    }

    public void setTarget(InvestigationNode target) {
        this.target = target;
    }
}