package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.ComplaintDto;
import net.urumbu.phys_lab_ms.entity.Complaint;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.entity.Student;

public class ComplaintMapper {
    public static ComplaintDto mapToDto (Complaint complaint) {
        if (complaint == null) return null;
        return ComplaintDto.builder()
                .complaintId(complaint.getComplaintId())
                .apparatusName(complaint.getApparatusName())
                .description(complaint.getDescription())
                .status(complaint.getStatus())
                .complaintDate(complaint.getComplaintDate())
                .resolvedBy(complaint.getResolvedBy().getStaffId())
                .studentId(complaint.getStudent().getStudentId())
                .build();
    }
    public static Complaint mapToEntity(ComplaintDto complaintDto) {
        if (complaintDto == null) return null;

        // Create stub Student if studentId exists
        Student student = null;
        if (complaintDto.getStudentId() != null) {
            student = new Student();
            student.setStudentId(complaintDto.getStudentId());
        }

        // Create stub Staff if resolvedBy exists
        Staff staff = null;
        if (complaintDto.getResolvedBy() != null) {
            staff = new Staff();
            staff.setStaffId(complaintDto.getResolvedBy());
        }

        return Complaint.builder()
                .complaintId(complaintDto.getComplaintId())
                .apparatusName(complaintDto.getApparatusName())
                .description(complaintDto.getDescription())
                .status(complaintDto.getStatus())
                .complaintDate(complaintDto.getComplaintDate())
                .student(student)        // FK mapped correctly
                .resolvedBy(staff)       // FK mapped correctly
                .build();
    }
}
