
package com.examguard.offline.controller;

import com.examguard.offline.entity.WatermarkRecord;
import com.examguard.offline.service.OfflineWatermarkRecordService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offline-watermarks")
@PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
public class OfflineWatermarkRecordController {

    private final OfflineWatermarkRecordService service;

    public OfflineWatermarkRecordController(
            OfflineWatermarkRecordService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public WatermarkRecord create(
            @RequestParam Long paperId,
            @RequestParam String recipientName,
            @RequestParam(required = false) String recipientEmail,
            @RequestParam(required = false) String examCenter,
            @RequestParam(required = false) String roomNumber,
            @RequestParam Long issuedBy) {

        return service.createRecord(
                paperId,
                recipientName,
                recipientEmail,
                examCenter,
                roomNumber,
                issuedBy
        );
    }

    @GetMapping("/{id}")
    public WatermarkRecord getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/paper/{paperId}")
    public List<WatermarkRecord> getByPaperId(
            @PathVariable Long paperId) {
        return service.getByPaperId(paperId);
    }

    @GetMapping("/verify/{code}")
    public WatermarkRecord verify(@PathVariable String code) {
        return service.getByCode(code);
    }
}
