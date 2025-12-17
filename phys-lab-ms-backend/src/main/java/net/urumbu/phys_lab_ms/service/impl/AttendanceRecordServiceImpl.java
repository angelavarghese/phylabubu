package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.AttendanceRecordId; // Required
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.mapper.AttendanceRecordMapper;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.service.AttendanceRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AttendanceRecordServiceImpl implements AttendanceRecordService {

    private final AttendanceRecordRepository recordRepository;

    @Override
    @Transactional
    public List<AttendanceRecordDto> updateAttendanceMarks(List<AttendanceRecordDto> recordsToUpdate) {

        List<AttendanceRecord> updatedEntities = recordsToUpdate.stream()
                .map(dto -> {
                    if (dto.getSessionId() == null || dto.getStudentId() == null) {
                        throw new IllegalArgumentException("Session ID and Student ID are required for updating attendance.");
                    }

                    // 1. Create the Composite Key ID object from DTO components
                    AttendanceRecordId compositeId = new AttendanceRecordId();
                    compositeId.setSessionId(dto.getSessionId());
                    compositeId.setStudentId(dto.getStudentId());

                    // 2. Find the existing record using the composite ID
                    // Note: JpaRepository's findById accepts the Composite Key type
                    AttendanceRecord existingRecord = recordRepository.findById(compositeId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Attendance Record not found for Session ID: " + dto.getSessionId() +
                                            " and Student ID: " + dto.getStudentId()));

                    // 3. Update the status field only
                    existingRecord.setStatus(dto.getStatus());
                    return existingRecord;
                })
                .toList();

        // 4. Bulk save and map back to DTOs
        List<AttendanceRecord> savedRecords = recordRepository.saveAll(updatedEntities);
        return savedRecords.stream()
                .map(AttendanceRecordMapper::mapToDto)
                .collect(Collectors.toList());
    }
}