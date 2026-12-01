
package com.examguard.exam.controller;

import com.examguard.exam.entity.PrintRecord;
import com.examguard.exam.service.PrintRecordService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/print-records")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class PrintRecordController {

    private final PrintRecordService printRecordService;

    public PrintRecordController(PrintRecordService printRecordService) {
        this.printRecordService = printRecordService;
    }

    public record PrintAuthorizationRequest(
            Long authorizedBy,
            String authorizedPerson,
            Integer copies,
            String distributionLocation
    ) {}

    @PostMapping("/authorize/{examId}")
    public PrintRecord authorizePrinting(
            @PathVariable Long examId,
            @RequestBody PrintAuthorizationRequest request) {

        return printRecordService.authorizePrinting(
                examId,
                request.authorizedBy(),
                request.authorizedPerson(),
                request.copies(),
                request.distributionLocation()
        );
    }

    @GetMapping
    public List<PrintRecord> getAllRecords() {
        return printRecordService.getAllRecords();
    }

    @GetMapping("/exam/{examId}")
    public List<PrintRecord> getRecordsByExam(
            @PathVariable Long examId) {
        return printRecordService.getRecordsByExam(examId);
    }

    @PatchMapping("/{id}/status")
    public PrintRecord updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return printRecordService.updateStatus(id, status.toUpperCase());
    }
}
