package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import net.urumbu.phys_lab_ms.service.BatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@AllArgsConstructor
public class BatchController {

    private final BatchService batchService;
    private final AttendanceSessionService attendanceSessionService;
    private final AuthzService authz;

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<BatchDto> createBatch(@RequestBody BatchDto batchDto) {
        return ResponseEntity.ok(batchService.createBatch(batchDto));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<BatchDto>> createBatchesBulk(@RequestBody List<BatchDto> batchDtos) {
        List<BatchDto> createdBatches = batchDtos.stream()
            .map(batchService::createBatch)
            .toList();
        return ResponseEntity.ok(createdBatches);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authz.canAccessBatch(#id, authentication)")
    public ResponseEntity<BatchDto> getBatchById(@PathVariable Long id) {
        return ResponseEntity.ok(batchService.getBatchById(id));
    }

    @GetMapping
    public ResponseEntity<List<BatchDto>> getAllBatches(Authentication authentication) {
        return ResponseEntity.ok(batchService.getAllBatches().stream()
                .filter(batch -> authz.canAccessBatch(batch.getBatchId(), authentication))
                .toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<BatchDto> updateBatch(@PathVariable Long id, @RequestBody BatchDto batchDto) {
        return ResponseEntity.ok(batchService.updateBatch(id, batchDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Void> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{batchId}/reminders")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Void> sendNextSessionReminders(@PathVariable Long batchId) {
        attendanceSessionService.sendNextSessionReminders(batchId);
        return ResponseEntity.ok().build();
    }
}