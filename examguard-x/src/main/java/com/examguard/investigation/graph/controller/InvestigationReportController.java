
package com.examguard.investigation.graph.controller;

import com.examguard.investigation.graph.service.InvestigationReportService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/investigation/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class InvestigationReportController {

    private final InvestigationReportService reportService;

    public InvestigationReportController(
            InvestigationReportService reportService
    ) {
        this.reportService = reportService;
    }

    // Generate and download investigation report
    @GetMapping("/{caseId}/download")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable Long caseId
    ) {

        String report = reportService.generateReport(caseId);

        byte[] reportBytes = report.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=ExamGuardX-Investigation-Report-"
                                + caseId + ".txt"
                )
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(reportBytes.length)
                .body(reportBytes);
    }

    // View investigation report in browser
    @GetMapping("/{caseId}")
    public ResponseEntity<String> viewReport(
            @PathVariable Long caseId
    ) {

        String report = reportService.generateReport(caseId);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(report);
    }
}
