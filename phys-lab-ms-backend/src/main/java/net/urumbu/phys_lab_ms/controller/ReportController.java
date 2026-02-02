package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    // Get session analytics (attendance + record completion)
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionAnalytics(@PathVariable Long sessionId) {
        Map<String, Object> analytics = reportService.getSessionAnalytics(sessionId);
        return ResponseEntity.ok(analytics);
    }

    // Get batch-wide analytics
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<Map<String, Object>> getBatchAnalytics(@PathVariable Long batchId) {
        Map<String, Object> analytics = reportService.getBatchAnalytics(batchId);
        return ResponseEntity.ok(analytics);
    }
}
