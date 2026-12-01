
package com.examguard.exam.controller;

import com.examguard.exam.entity.WatermarkRecord;
import com.examguard.exam.service.WatermarkService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watermarks")
public class WatermarkController {

    private final WatermarkService watermarkService;

    public WatermarkController(WatermarkService watermarkService) {
        this.watermarkService = watermarkService;
    }

    @PostMapping("/generate/{printRecordId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    public WatermarkRecord generate(
            @PathVariable Long printRecordId) {
        return watermarkService.generateWatermark(printRecordId);
    }

    @GetMapping("/verify/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    public WatermarkRecord verify(@PathVariable String code) {
        return watermarkService.findByCode(code);
    }

    @GetMapping("/print-record/{printRecordId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_OFFICER')")
    public List<WatermarkRecord> getByPrintRecord(
            @PathVariable Long printRecordId) {
        return watermarkService.getByPrintRecord(printRecordId);
    }
}
