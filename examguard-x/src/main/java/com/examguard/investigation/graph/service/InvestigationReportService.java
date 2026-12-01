
package com.examguard.investigation.graph.service;

import com.examguard.investigation.graph.entity.InvestigationCase;
import com.examguard.investigation.graph.entity.InvestigationNode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InvestigationReportService {

    private final InvestigationCaseService caseService;
    private final InvestigationGraphService graphService;

    public InvestigationReportService(
            InvestigationCaseService caseService,
            InvestigationGraphService graphService
    ) {
        this.caseService = caseService;
        this.graphService = graphService;
    }

    public String generateReport(Long caseId) {

        InvestigationCase investigationCase =
                caseService.getCaseById(caseId);

        List<InvestigationNode> evidenceList =
                graphService.getAllEvidence();

        StringBuilder report = new StringBuilder();

        report.append("========================================\n");
        report.append("             EXAMGUARD-X\n");
        report.append("       INVESTIGATION REPORT\n");
        report.append("========================================\n\n");

        report.append("REPORT GENERATED: ")
                .append(LocalDateTime.now())
                .append("\n\n");

        report.append("1. INVESTIGATION CASE DETAILS\n");
        report.append("----------------------------------------\n");

        report.append("Case Number: ")
                .append(investigationCase.getCaseNumber())
                .append("\n");

        report.append("Title: ")
                .append(investigationCase.getTitle())
                .append("\n");

        report.append("Description: ")
                .append(investigationCase.getDescription())
                .append("\n");

        report.append("Status: ")
                .append(investigationCase.getStatus())
                .append("\n");

        report.append("Priority: ")
                .append(investigationCase.getPriority())
                .append("\n");

        report.append("Assigned To: ")
                .append(investigationCase.getAssignedTo())
                .append("\n");

        report.append("Created By: ")
                .append(investigationCase.getCreatedBy())
                .append("\n");

        report.append("Created At: ")
                .append(investigationCase.getCreatedAt())
                .append("\n\n");

        report.append("2. INVESTIGATION EVIDENCE\n");
        report.append("----------------------------------------\n");

        report.append("Total Evidence Records: ")
                .append(evidenceList.size())
                .append("\n\n");

        int count = 1;

        for (InvestigationNode evidence : evidenceList) {

            report.append("Evidence #")
                    .append(count++)
                    .append("\n");

            report.append("Evidence ID: ")
                    .append(evidence.getId())
                    .append("\n");

            report.append("Evidence Type: ")
                    .append(evidence.getEvidenceType())
                    .append("\n");

            report.append("Reference ID: ")
                    .append(evidence.getReferenceId())
                    .append("\n");

            report.append("Title: ")
                    .append(evidence.getTitle())
                    .append("\n");

            report.append("Description: ")
                    .append(evidence.getDescription())
                    .append("\n");

            report.append("Recorded At: ")
                    .append(evidence.getCreatedAt())
                    .append("\n");

            report.append("Relationships: ")
                    .append(evidence.getRelationships() == null
                            ? 0
                            : evidence.getRelationships().size())
                    .append("\n\n");
        }

        report.append("3. INVESTIGATION SUMMARY\n");
        report.append("----------------------------------------\n");

        report.append("This report contains the investigation case ");
        report.append("details and evidence records currently stored ");
        report.append("in the ExamGuard-X investigation graph.\n\n");

        report.append("Note: Evidence listed here is not automatically ");
        report.append("proof of a question-paper leak. Findings require ");
        report.append("review and verification by an authorized investigator.\n\n");

        report.append("========================================\n");
        report.append("          END OF REPORT\n");
        report.append("========================================\n");

        return report.toString();
    }
}
