
package com.examguard.offline.controller;

import com.examguard.offline.entity.WatermarkRecord;
import com.examguard.offline.service.WatermarkRecordService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watermarks")
public class WatermarkRecordController {

    private final WatermarkRecordService watermarkRecordService;

    public WatermarkRecordController(
            WatermarkRecordService watermarkRecordService) {
        this.watermarkRecordService = watermarkRecordService;
    }

    @PostMapping
    public ResponseEntity<WatermarkRecord> createWatermark(
            @Valid @RequestBody WatermarkRecord record) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(watermarkRecordService.createWatermark(record));
    }

    @GetMapping
    public ResponseEntity<List<WatermarkRecord>> getAllWatermarks() {

        return ResponseEntity.ok(
                watermarkRecordService.getAllWatermarks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WatermarkRecord> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                watermarkRecordService.getById(id));
    }

    @GetMapping("/code/{watermarkCode}")
    public ResponseEntity<WatermarkRecord> getByCode(
            @PathVariable String watermarkCode) {

        return ResponseEntity.ok(
                watermarkRecordService.getByCode(watermarkCode));
    }

    @GetMapping("/paper/{paperId}")
    public ResponseEntity<List<WatermarkRecord>> getByPaperId(
            @PathVariable Long paperId) {

        return ResponseEntity.ok(
                watermarkRecordService.getByPaperId(paperId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<WatermarkRecord>> getByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                watermarkRecordService.getByStatus(status));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<WatermarkRecord> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return ResponseEntity.ok(
                watermarkRecordService.updateStatus(id, status));
    }
}
