package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ExperimentListDto;
import net.urumbu.phys_lab_ms.service.ExperimentListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/experiments_list") // Base URL: /api/experiments
public class ExperimentListController {

    private final ExperimentListService experimentListService;

    // --- 1. Create Single Experiment (POST) ---
    // URL: POST http://localhost:8080/api/experiments
    @PostMapping
    public ResponseEntity<ExperimentListDto> createExperiment(@RequestBody ExperimentListDto experimentListDto) {
        ExperimentListDto saved = experimentListService.createExperiment(experimentListDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED); // Returns 201 Created
    }

    // --- 2. Create Multiple Experiments (BULK POST) ---
    // URL: POST http://localhost:8080/api/experiments/bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<ExperimentListDto>> createExperiments(@RequestBody List<ExperimentListDto> experimentListDtos) {
        List<ExperimentListDto> savedExperiments = experimentListService.createExperiments(experimentListDtos);
        return new ResponseEntity<>(savedExperiments, HttpStatus.CREATED); // Returns 201 Created
    }

    // --- 3. Get Experiment by ID (GET) ---
    // URL: GET http://localhost:8080/api/experiments/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ExperimentListDto> getExperimentById(@PathVariable("id") Long experimentId) {
        ExperimentListDto dto = experimentListService.getExperimentById(experimentId);
        return ResponseEntity.ok(dto); // Returns 200 OK
    }

    // --- 4. Get All Experiments (GET) ---
    // URL: GET http://localhost:8080/api/experiments
    @GetMapping
    public ResponseEntity<List<ExperimentListDto>> getAllExperiments() {
        List<ExperimentListDto> experiments = experimentListService.getAllExperiments();
        return ResponseEntity.ok(experiments); // Returns 200 OK
    }

    // --- 5. Update Experiment (PUT) ---
    // URL: PUT http://localhost:8080/api/experiments/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ExperimentListDto> updateExperiment(
            @PathVariable Long id,
            @RequestBody ExperimentListDto experimentListDto) {
        ExperimentListDto updated = experimentListService.updateExperiment(id, experimentListDto);
        return ResponseEntity.ok(updated); // Returns 200 OK
    }

    // --- 6. Delete Experiment (DELETE) ---
    // URL: DELETE http://localhost:8080/api/experiments/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExperiment(@PathVariable Long id) {
        experimentListService.deleteExperiment(id);
        return ResponseEntity.ok("Experiment deleted successfully."); // Returns 200 OK
    }
}