package net.urumbu.phys_lab_ms.controller;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ComplaintDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.ComplaintService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@AllArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final AuthzService authz;

    @PostMapping
    @PreAuthorize("@authz.canCreateComplaint(#complaintDto.studentId, authentication)")
    public ResponseEntity<ComplaintDto> createComplaint(@RequestBody ComplaintDto complaintDto) {
        ComplaintDto saved = complaintService.createComplaint(complaintDto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ComplaintDto>> getAllComplaints(Authentication authentication) {
        return ResponseEntity.ok(complaintService.getAllComplaints().stream()
                .filter(complaint -> authz.canReadComplaint(complaint.getStudentId(), authentication))
                .toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authz.canManageComplaint(#id, authentication)")
    public ResponseEntity<ComplaintDto> updateComplaint(
            @PathVariable Long id,
            @RequestBody ComplaintDto complaintDto,
            Authentication authentication) {
        if (complaintDto.getResolvedBy() != null) {
            complaintDto.setResolvedBy(authz.isStaff(authentication)
                    ? authz.currentUserId(authentication) : null);
        }
        ComplaintDto updated = complaintService.updateComplaint(id, complaintDto);
        return ResponseEntity.ok(updated);
    }
}