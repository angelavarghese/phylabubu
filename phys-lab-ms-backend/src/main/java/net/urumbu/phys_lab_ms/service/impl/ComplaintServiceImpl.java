package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.ComplaintDto;
import net.urumbu.phys_lab_ms.entity.Complaint;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.repository.ComplaintRepository;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import net.urumbu.phys_lab_ms.service.ComplaintService;
import net.urumbu.phys_lab_ms.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ComplaintDto createComplaint(ComplaintDto complaintDto) {
        Student student = studentRepository.findById(complaintDto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + complaintDto.getStudentId()));

        Complaint complaint = Complaint.builder()
                .student(student)
                .apparatusName(complaintDto.getApparatusName())
                .description(complaintDto.getDescription())
                .complaintDate(complaintDto.getComplaintDate())
                .status("pending")
                .build();

        Complaint saved = complaintRepository.save(complaint);

        // Notify all staff members about the new complaint
        List<Staff> allStaff = staffRepository.findAll();
        String message = "New Complaint: " + saved.getApparatusName() + " by " + student.getStudentName();
        for (Staff staff : allStaff) {
            notificationService.createNotification(staff.getStaffId(), message, "COMPLAINT_FILED");
        }

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintDto> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ComplaintDto updateComplaint(Long id, ComplaintDto complaintDto) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + id));

        if (complaintDto.getStatus() != null) {
            complaint.setStatus(complaintDto.getStatus());
        }

        if (complaintDto.getResolvedBy() != null) {
            Staff staff = staffRepository.findById(complaintDto.getResolvedBy())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + complaintDto.getResolvedBy()));
            complaint.setResolvedBy(staff);
        }

        Complaint updated = complaintRepository.save(complaint);
        return mapToDto(updated);
    }

    private ComplaintDto mapToDto(Complaint complaint) {
        return ComplaintDto.builder()
                .complaintId(complaint.getComplaintId())
                .studentId(complaint.getStudent().getStudentId())
                .apparatusName(complaint.getApparatusName())
                .description(complaint.getDescription())
                .complaintDate(complaint.getComplaintDate())
                .status(complaint.getStatus())
                .resolvedBy(complaint.getResolvedBy() != null ? complaint.getResolvedBy().getStaffId() : null)
                .build();
    }
}