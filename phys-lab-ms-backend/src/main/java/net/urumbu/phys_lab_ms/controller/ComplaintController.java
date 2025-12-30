package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ComplaintDto;
import net.urumbu.phys_lab_ms.service.ComplaintService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@AllArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<ComplaintDto> createComplaint(@RequestBody ComplaintDto complaintDto) {
        ComplaintDto saved = complaintService.createComplaint(complaintDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ComplaintDto>> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComplaintDto> updateComplaint(@PathVariable Long id, @RequestBody ComplaintDto complaintDto) {
        ComplaintDto updated = complaintService.updateComplaint(id, complaintDto);
        return ResponseEntity.ok(updated);
    }
}