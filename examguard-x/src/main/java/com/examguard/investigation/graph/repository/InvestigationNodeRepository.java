package com.examguard.investigation.graph.repository;

import com.examguard.investigation.graph.entity.InvestigationNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;

import java.util.List;
import java.util.Optional;

public interface InvestigationNodeRepository
        extends Neo4jRepository<InvestigationNode, Long> {

    Optional<InvestigationNode> findByReferenceId(String referenceId);

    List<InvestigationNode> findByEvidenceType(String evidenceType);

    List<InvestigationNode> findByTitleContainingIgnoreCase(String title);
}