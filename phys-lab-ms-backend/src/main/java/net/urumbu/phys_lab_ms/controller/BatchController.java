package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import net.urumbu.phys_lab_ms.service.BatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@AllArgsConstructor
public class BatchController {

    private final BatchService batchService;
    private final AttendanceSessionService attendanceSessionService;

    @PostMapping
    public ResponseEntity<BatchDto> createBatch(@RequestBody BatchDto batchDto) {
        return ResponseEntity.ok(batchService.createBatch(batchDto));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<BatchDto>> createBatchesBulk(@RequestBody List<BatchDto> batchDtos) {
        List<BatchDto> createdBatches = batchDtos.stream()
            .map(batchService::createBatch)
            .toList();
        return ResponseEntity.ok(createdBatches);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BatchDto> getBatchById(@PathVariable Long id) {
        return ResponseEntity.ok(batchService.getBatchById(id));
    }

    @GetMapping
    public ResponseEntity<List<BatchDto>> getAllBatches() {
        return ResponseEntity.ok(batchService.getAllBatches());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BatchDto> updateBatch(@PathVariable Long id, @RequestBody BatchDto batchDto) {
        return ResponseEntity.ok(batchService.updateBatch(id, batchDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{batchId}/reminders")
    public ResponseEntity<Void> sendNextSessionReminders(@PathVariable Long batchId) {
        attendanceSessionService.sendNextSessionReminders(batchId);
        return ResponseEntity.ok().build();
    }
}