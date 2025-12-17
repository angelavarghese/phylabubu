package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.dto.StaffDto;
import java.util.List;

public interface StaffService {
    StaffDto createStaff(StaffDto staffDto);
    List<StaffDto> createStaffList(List<StaffDto> staffDtos);
    StaffDto getStaffById(Long staffId);
    List<StaffDto> getAllStaff();
    StaffDto updateStaff(Long staffId, StaffDto staffDto);
    void deleteStaff(Long staffId);
}