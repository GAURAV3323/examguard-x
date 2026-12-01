
package com.examguard.exam.service;

import com.examguard.exam.entity.OnlineExam;
import com.examguard.exam.entity.PrintRecord;
import com.examguard.exam.repository.OnlineExamRepository;
import com.examguard.exam.repository.PrintRecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PrintRecordService {

    private final PrintRecordRepository printRecordRepository;
    private final OnlineExamRepository onlineExamRepository;

    public PrintRecordService(
            PrintRecordRepository printRecordRepository,
            OnlineExamRepository onlineExamRepository) {
        this.printRecordRepository = printRecordRepository;
        this.onlineExamRepository = onlineExamRepository;
    }

    public PrintRecord authorizePrinting(
            Long examId,
            Long authorizedBy,
            String authorizedPerson,
            Integer copies,
            String distributionLocation) {

        if (examId == null) {
            throw new IllegalArgumentException("Exam ID is required");
        }

        if (authorizedBy == null || authorizedPerson == null
                || authorizedPerson.isBlank()) {
            throw new IllegalArgumentException("Authorized person is required");
        }

        if (copies == null || copies <= 0) {
            throw new IllegalArgumentException("Copies must be greater than zero");
        }

        if (distributionLocation == null || distributionLocation.isBlank()) {
            throw new IllegalArgumentException("Distribution location is required");
        }

        OnlineExam exam = onlineExamRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        PrintRecord record = new PrintRecord();
        record.setExam(exam);
        record.setAuthorizedBy(authorizedBy);
        record.setAuthorizedPerson(authorizedPerson);
        record.setCopies(copies);
        record.setDistributionLocation(distributionLocation);
        record.setStatus("AUTHORIZED");

        return printRecordRepository.save(record);
    }

    public List<PrintRecord> getAllRecords() {
        return printRecordRepository.findAll();
    }

    public List<PrintRecord> getRecordsByExam(Long examId) {
        return printRecordRepository.findByExamId(examId);
    }

    public PrintRecord updateStatus(Long id, String status) {

        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }

        String normalizedStatus = status.toUpperCase();

        if (!List.of(
                "AUTHORIZED", "PRINTED", "DISTRIBUTED", "CANCELLED"
        ).contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid printing status");
        }

        PrintRecord record = printRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Print record not found"));

        String currentStatus = record.getStatus();

        if ("CANCELLED".equals(currentStatus)
                || "DISTRIBUTED".equals(currentStatus)) {
            throw new IllegalStateException(
                    "Cannot change a cancelled or distributed print record");
        }

        if ("PRINTED".equals(normalizedStatus)
                && !"PRINTED".equals(currentStatus)) {
            record.setPrintedAt(LocalDateTime.now());
        }

        if ("AUTHORIZED".equals(normalizedStatus)
                && !"AUTHORIZED".equals(currentStatus)) {
            throw new IllegalStateException(
                    "Cannot move a print record back to AUTHORIZED");
        }

        record.setStatus(normalizedStatus);

        return printRecordRepository.save(record);
    }
}
