package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.BatchDto;
import net.urumbu.phys_lab_ms.service.BatchService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchService batchService;

    @PostMapping
    public ResponseEntity<BatchDto> createBatch(@RequestBody BatchDto batchDto) {
        BatchDto saved = batchService.createBatch(batchDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<BatchDto>> createBatches(@RequestBody List<BatchDto> batchDtos) {
        List<BatchDto> savedBatches = batchService.createBatches(batchDtos);
        return new ResponseEntity<>(savedBatches, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BatchDto> getBatchById(@PathVariable("id") Long batchId) {
        BatchDto dto = batchService.getBatchById(batchId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<BatchDto>> getAllBatches() {
        List<BatchDto> batches = batchService.getAllBatches();
        return ResponseEntity.ok(batches);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BatchDto> updateBatch(
            @PathVariable Long id,
            @RequestBody BatchDto batchDto) {
        BatchDto updated = batchService.updateBatch(id, batchDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return ResponseEntity.ok("Batch deleted successfully.");
    }
}