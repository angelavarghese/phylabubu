package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.StaffDto;
import net.urumbu.phys_lab_ms.entity.Staff;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.StaffMapper;
import net.urumbu.phys_lab_ms.repository.StaffRepository;
import net.urumbu.phys_lab_ms.service.StaffService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;

    @Override
    public StaffDto createStaff(StaffDto staffDto) {
        Staff staff = StaffMapper.mapToEntity(staffDto);
        Staff saved = staffRepository.save(staff);
        return StaffMapper.mapToDto(saved);
    }

    @Override
    @Transactional
    public List<StaffDto> createStaffList(List<StaffDto> staffDtos) {
        List<Staff> entitiesToSave = staffDtos.stream()
                .map(StaffMapper::mapToEntity)
                .toList();
        List<Staff> savedEntities = staffRepository.saveAll(entitiesToSave);
        return savedEntities.stream()
                .map(StaffMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public StaffDto getStaffById(Long staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Staff ID not found: " + staffId));
        return StaffMapper.mapToDto(staff);
    }

    @Override
    public List<StaffDto> getAllStaff() {
        return staffRepository.findAll()
                .stream()
                .map(StaffMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public StaffDto updateStaff(Long staffId, StaffDto updatedDto) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Staff ID not found: " + staffId));

        staff.setStaffName(updatedDto.getStaffName());
        staff.setStaffEmail(updatedDto.getStaffEmail());

        Staff saved = staffRepository.save(staff);
        return StaffMapper.mapToDto(saved);
    }

    @Override
    public void deleteStaff(Long staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Staff ID not found: " + staffId));
        staffRepository.delete(staff);
    }
}