
package com.examguard.investigation.graph.service;

import com.examguard.investigation.graph.entity.InvestigationCase;
import com.examguard.investigation.graph.repository.InvestigationCaseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InvestigationCaseService {

    private final InvestigationCaseRepository repository;

    public InvestigationCaseService(
            InvestigationCaseRepository repository
    ) {
        this.repository = repository;
    }

    // Create a new investigation case
    public InvestigationCase createCase(InvestigationCase investigationCase) {

        if (investigationCase.getTitle() == null
                || investigationCase.getTitle().isBlank()) {
            throw new IllegalArgumentException("Case title is required");
        }

        String caseNumber = "EGX-" +
                UUID.randomUUID().toString()
                        .substring(0, 8)
                        .toUpperCase();

        investigationCase.setCaseNumber(caseNumber);

        if (investigationCase.getStatus() == null
                || investigationCase.getStatus().isBlank()) {
            investigationCase.setStatus("OPEN");
        }

        if (investigationCase.getPriority() == null
                || investigationCase.getPriority().isBlank()) {
            investigationCase.setPriority("MEDIUM");
        }

        return repository.save(investigationCase);
    }

    // Get all investigation cases
    @Transactional(readOnly = true)
    public List<InvestigationCase> getAllCases() {
        return repository.findAll();
    }

    // Get case by ID
    @Transactional(readOnly = true)
    public InvestigationCase getCaseById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Investigation case not found: " + id));
    }

    // Get case by case number
    @Transactional(readOnly = true)
    public InvestigationCase getCaseByNumber(String caseNumber) {
        return repository.findByCaseNumber(caseNumber)
                .orElseThrow(() ->
                        new RuntimeException("Investigation case not found: " + caseNumber));
    }

    // Filter cases by status
    @Transactional(readOnly = true)
    public List<InvestigationCase> getCasesByStatus(String status) {
        return repository.findByStatus(status);
    }

    // Filter cases by priority
    @Transactional(readOnly = true)
    public List<InvestigationCase> getCasesByPriority(String priority) {
        return repository.findByPriority(priority);
    }

    // Update case status
    public InvestigationCase updateStatus(Long id, String status) {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }

        if (!List.of("OPEN", "IN_PROGRESS", "CLOSED", "ON_HOLD")
                .contains(status.toUpperCase())) {
            throw new IllegalArgumentException("Invalid investigation case status");
        }

        InvestigationCase investigationCase = getCaseById(id);
        investigationCase.setStatus(status.toUpperCase());

        return repository.save(investigationCase);
    }

    // Assign case to an investigator
    public InvestigationCase assignCase(Long id, String assignedTo) {

        if (assignedTo == null || assignedTo.isBlank()) {
            throw new IllegalArgumentException("Assignee is required");
        }

        InvestigationCase investigationCase = getCaseById(id);
        investigationCase.setAssignedTo(assignedTo);

        return repository.save(investigationCase);
    }

    // Delete case
    public void deleteCase(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Investigation case not found: " + id);
        }

        repository.deleteById(id);
    }
}
