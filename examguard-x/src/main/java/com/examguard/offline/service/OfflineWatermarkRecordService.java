
package com.examguard.offline.service;

import com.examguard.offline.entity.WatermarkRecord;
import com.examguard.offline.repository.OfflineWatermarkRecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
@Transactional
public class OfflineWatermarkRecordService {

    private final OfflineWatermarkRecordRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    public OfflineWatermarkRecordService(
            OfflineWatermarkRecordRepository repository) {
        this.repository = repository;
    }

    public WatermarkRecord createRecord(
            Long paperId,
            String recipientName,
            String recipientEmail,
            String examCenter,
            String roomNumber,
            Long issuedBy) {

        byte[] randomBytes = new byte[24];
        secureRandom.nextBytes(randomBytes);

        String code = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        WatermarkRecord record = new WatermarkRecord();
        record.setPaperId(paperId);
        record.setWatermarkCode(code);
        record.setRecipientName(recipientName);
        record.setRecipientEmail(recipientEmail);
        record.setExamCenter(examCenter);
        record.setRoomNumber(roomNumber);
        record.setIssuedBy(issuedBy);

        return repository.save(record);
    }

    @Transactional(readOnly = true)
    public WatermarkRecord getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Offline watermark record not found"));
    }

    @Transactional(readOnly = true)
    public List<WatermarkRecord> getByPaperId(Long paperId) {
        return repository.findByPaperId(paperId);
    }

    @Transactional(readOnly = true)
    public WatermarkRecord getByCode(String code) {
        return repository.findByWatermarkCode(code)
                .orElseThrow(() ->
                        new RuntimeException("Offline watermark record not found"));
    }
}
