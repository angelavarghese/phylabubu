package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.ComplaintDto;
import java.util.List;

public interface ComplaintService {
    ComplaintDto createComplaint(ComplaintDto complaintDto);
    List<ComplaintDto> getAllComplaints();
    ComplaintDto updateComplaint(Long id, ComplaintDto complaintDto);
}