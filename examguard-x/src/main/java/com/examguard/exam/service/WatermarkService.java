
package com.examguard.exam.service;

import com.examguard.exam.entity.PrintRecord;
import com.examguard.exam.entity.WatermarkRecord;
import com.examguard.exam.repository.PrintRecordRepository;
import com.examguard.exam.repository.WatermarkRecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
@Transactional
public class WatermarkService {

    private final WatermarkRecordRepository watermarkRepository;
    private final PrintRecordRepository printRecordRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public WatermarkService(
            WatermarkRecordRepository watermarkRepository,
            PrintRecordRepository printRecordRepository) {
        this.watermarkRepository = watermarkRepository;
        this.printRecordRepository = printRecordRepository;
    }

    public WatermarkRecord generateWatermark(Long printRecordId) {

        PrintRecord printRecord = printRecordRepository.findById(printRecordId)
                .orElseThrow(() -> new RuntimeException("Print record not found"));

        if (!"AUTHORIZED".equals(printRecord.getStatus())
                && !"PRINTED".equals(printRecord.getStatus())) {
            throw new IllegalStateException(
                    "Watermark can only be generated for authorized or printed records");
        }

        byte[] randomBytes = new byte[24];
        secureRandom.nextBytes(randomBytes);

        String code = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        WatermarkRecord record = new WatermarkRecord();
        record.setPrintRecord(printRecord);
        record.setPaperId(printRecord.getExam().getPaperId());
        record.setWatermarkCode(code);
        record.setWatermarkText(
                "EXAMGUARD-X | TRACE ID: " + code
                        + " | AUTHORIZED COPY: " + printRecord.getId());

        return watermarkRepository.save(record);
    }

    public WatermarkRecord findByCode(String code) {
        return watermarkRepository.findByWatermarkCode(code)
                .orElseThrow(() -> new RuntimeException("Watermark not found"));
    }

    public List<WatermarkRecord> getByPrintRecord(Long printRecordId) {
        return watermarkRepository.findByPrintRecordId(printRecordId);
    }
}
