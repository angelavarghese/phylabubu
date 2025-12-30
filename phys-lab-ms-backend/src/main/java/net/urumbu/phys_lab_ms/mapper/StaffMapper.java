package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.StaffDto;
import net.urumbu.phys_lab_ms.entity.Staff;

public class StaffMapper {

    public static StaffDto mapToDto(Staff staff) {
        if (staff == null) return null;

        return StaffDto.builder()
                .staffId(staff.getStaffId())
                .staffName(staff.getStaffName())
                .staffEmail(staff.getStaffEmail())
                .build();
    }

    public static Staff mapToEntity(StaffDto dto) {
        if (dto == null) return null;

        return Staff.builder()
                .staffId(dto.getStaffId())       // existing staff ID (if updating)
                .staffName(dto.getStaffName())
                .staffEmail(dto.getStaffEmail())
                .password(dto.getPassword()) // May be null for bulk imports
                .build();
    }
}
