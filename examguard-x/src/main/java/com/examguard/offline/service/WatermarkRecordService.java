
package com.examguard.offline.service;

import com.examguard.exception.ResourceNotFoundException;
import com.examguard.offline.entity.WatermarkRecord;
import com.examguard.offline.repository.WatermarkRecordRepository;
import com.examguard.paper.repository.QuestionPaperRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class WatermarkRecordService {

    private final WatermarkRecordRepository watermarkRecordRepository;
    private final QuestionPaperRepository questionPaperRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public WatermarkRecordService(
            WatermarkRecordRepository watermarkRecordRepository,
            QuestionPaperRepository questionPaperRepository) {
        this.watermarkRecordRepository = watermarkRecordRepository;
        this.questionPaperRepository = questionPaperRepository;
    }

    @Transactional
    public WatermarkRecord createWatermark(WatermarkRecord record) {
        if (record == null) {
            throw new IllegalArgumentException(
                    "Watermark record is required");
        }

        if (record.getPaperId() == null || record.getPaperId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid question paper ID is required");
        }

        if (record.getRecipientName() == null
                || record.getRecipientName().isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient name is required");
        }

        if (!questionPaperRepository.existsById(record.getPaperId())) {
            throw new ResourceNotFoundException(
                    "Question paper not found: " + record.getPaperId());
        }

        record.setWatermarkCode(generateUniqueWatermarkCode());
        record.setStatus("ISSUED");

        return watermarkRecordRepository.save(record);
    }

    private String generateUniqueWatermarkCode() {
        String code;

        do {
            String uuidPart = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);

            int randomNumber = secureRandom.nextInt(1_000_000);

            code = String.format(
                    Locale.ROOT,
                    "EGX-%s-%06d",
                    uuidPart,
                    randomNumber
            );

        } while (watermarkRecordRepository.existsByWatermarkCode(code));

        return code;
    }

    public List<WatermarkRecord> getAllWatermarks() {
        return watermarkRecordRepository.findAll();
    }

    public WatermarkRecord getWatermarkById(Long id) {
        return watermarkRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Watermark record not found: " + id));
    }

    public WatermarkRecord getWatermarkByCode(String code) {
        return watermarkRecordRepository.findByWatermarkCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Watermark code not found: " + code));
    }

    public List<WatermarkRecord> getWatermarksByPaperId(Long paperId) {
        if (paperId == null || paperId <= 0) {
            throw new IllegalArgumentException(
                    "A valid question paper ID is required");
        }

        return watermarkRecordRepository.findByPaperId(paperId);
    }

    public List<WatermarkRecord> getWatermarksByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Watermark status is required");
        }

        return watermarkRecordRepository.findByStatus(
                status.trim().toUpperCase(Locale.ROOT));
    }

    /*
     * Compatibility methods used by the existing controller.
     */
    public WatermarkRecord getById(Long id) {
        return getWatermarkById(id);
    }

    public WatermarkRecord getByCode(String code) {
        return getWatermarkByCode(code);
    }

    public List<WatermarkRecord> getByPaperId(Long paperId) {
        return getWatermarksByPaperId(paperId);
    }

    public List<WatermarkRecord> getByStatus(String status) {
        return getWatermarksByStatus(status);
    }

    /*
     * Direct status changes are disabled.
     * Status transitions must be driven by validated custody events.
     */
    public WatermarkRecord updateStatus(Long id, String status) {
        throw new IllegalStateException(
                "Direct status updates are disabled. "
                        + "Use validated custody events to update the watermark status."
        );
    }
}
