package net.urumbu.phys_lab_ms.service.impl;

import lombok.AllArgsConstructor;
import net.urumbu.phys_lab_ms.entity.AttendanceRecord;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.service.ReportService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExperimentRecordRepository experimentRecordRepository;

    @Override
    public Map<String, Object> getSessionAnalytics(Long sessionId) {
        // Verify session exists
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        // Get attendance records
        List<AttendanceRecord> attendanceRecords = attendanceRecordRepository.findByAttendanceSession_SessionId(sessionId);
        
        long totalStudents = attendanceRecords.size();
        long presentCount = attendanceRecords.stream()
                .filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus()))
                .count();
        long absentCount = attendanceRecords.stream()
                .filter(r -> "ABSENT".equalsIgnoreCase(r.getStatus()))
                .count();
        
        double attendancePercentage = totalStudents > 0 ? (presentCount * 100.0) / totalStudents : 0.0;

        // Get experiment records for this session
        List<ExperimentRecord> experimentRecords = experimentRecordRepository.findByIdSessionId(sessionId);
        
        long totalExperiments = experimentRecords.size();
        long completedRecords = experimentRecords.stream()
                .filter(r -> "COMPLETED".equalsIgnoreCase(r.getStatus()))
                .count();
        long verifiedRecords = experimentRecords.stream()
                .filter(r -> "VERIFIED".equalsIgnoreCase(r.getStatus()))
                .count();
        long pendingRecords = experimentRecords.stream()
                .filter(r -> "PENDING".equalsIgnoreCase(r.getStatus()))
                .count();
        long unassignedRecords = experimentRecords.stream()
                .filter(r -> "UNASSIGNED".equalsIgnoreCase(r.getStatus()))
                .count();
        
        double completionRate = totalExperiments > 0 ? (completedRecords * 100.0) / totalExperiments : 0.0;
        double verificationRate = totalExperiments > 0 ? (verifiedRecords * 100.0) / totalExperiments : 0.0;

        // Group attendance by status for chart
        Map<String, Long> attendanceBreakdown = attendanceRecords.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getStatus, Collectors.counting()));

        // Group records by status for chart
        Map<String, Long> recordsBreakdown = experimentRecords.stream()
                .collect(Collectors.groupingBy(
                    r -> r.getStatus() != null ? r.getStatus() : "UNKNOWN", 
                    Collectors.counting()
                ));

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", sessionId);
        result.put("sessionDate", session.getSessionDate() != null ? session.getSessionDate().toString() : null);
        result.put("batchId", session.getBatch() != null ? session.getBatch().getBatchId() : null);
        
        // Attendance stats
        result.put("totalStudents", totalStudents);
        result.put("presentCount", presentCount);
        result.put("absentCount", absentCount);
        result.put("attendancePercentage", Math.round(attendancePercentage * 100.0) / 100.0);
        result.put("attendanceBreakdown", attendanceBreakdown);
        
        // Record stats
        result.put("totalExperiments", totalExperiments);
        result.put("completedRecords", completedRecords);
        result.put("verifiedRecords", verifiedRecords);
        result.put("pendingRecords", pendingRecords);
        result.put("unassignedRecords", unassignedRecords);
        result.put("completionRate", Math.round(completionRate * 100.0) / 100.0);
        result.put("verificationRate", Math.round(verificationRate * 100.0) / 100.0);
        result.put("recordsBreakdown", recordsBreakdown);
        
        return result;
    }

    @Override
    public Map<String, Object> getBatchAnalytics(Long batchId) {
        // Get all sessions for this batch
        List<AttendanceSession> sessions = sessionRepository.findByBatch_BatchId(batchId);
        
        if (sessions.isEmpty()) {
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("batchId", batchId);
            emptyResult.put("totalSessions", 0);
            emptyResult.put("message", "No sessions found for this batch");
            return emptyResult;
        }

        // Aggregate attendance across all sessions
        long totalAttendanceRecords = 0;
        long totalPresent = 0;
        long totalAbsent = 0;
        
        for (AttendanceSession session : sessions) {
            List<AttendanceRecord> records = attendanceRecordRepository.findByAttendanceSession_SessionId(session.getSessionId());
            totalAttendanceRecords += records.size();
            totalPresent += records.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
            totalAbsent += records.stream().filter(r -> "ABSENT".equalsIgnoreCase(r.getStatus())).count();
        }

        double overallAttendancePercentage = totalAttendanceRecords > 0 ? (totalPresent * 100.0) / totalAttendanceRecords : 0.0;

        // Aggregate experiment records across all sessions
        long totalExperimentRecords = 0;
        long totalCompleted = 0;
        long totalVerified = 0;
        long totalPending = 0;
        long totalUnassigned = 0;
        
        for (AttendanceSession session : sessions) {
            List<ExperimentRecord> records = experimentRecordRepository.findByIdSessionId(session.getSessionId());
            totalExperimentRecords += records.size();
            totalCompleted += records.stream().filter(r -> "COMPLETED".equalsIgnoreCase(r.getStatus())).count();
            totalVerified += records.stream().filter(r -> "VERIFIED".equalsIgnoreCase(r.getStatus())).count();
            totalPending += records.stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count();
            totalUnassigned += records.stream().filter(r -> "UNASSIGNED".equalsIgnoreCase(r.getStatus())).count();
        }

        double overallCompletionRate = totalExperimentRecords > 0 ? (totalCompleted * 100.0) / totalExperimentRecords : 0.0;
        double overallVerificationRate = totalExperimentRecords > 0 ? (totalVerified * 100.0) / totalExperimentRecords : 0.0;

        Map<String, Object> result = new HashMap<>();
        result.put("batchId", batchId);
        result.put("totalSessions", sessions.size());
        
        // Attendance stats
        result.put("totalAttendanceRecords", totalAttendanceRecords);
        result.put("totalPresent", totalPresent);
        result.put("totalAbsent", totalAbsent);
        result.put("overallAttendancePercentage", Math.round(overallAttendancePercentage * 100.0) / 100.0);
        
        // Record stats
        result.put("totalExperimentRecords", totalExperimentRecords);
        result.put("totalCompleted", totalCompleted);
        result.put("totalVerified", totalVerified);
        result.put("totalPending", totalPending);
        result.put("totalUnassigned", totalUnassigned);
        result.put("overallCompletionRate", Math.round(overallCompletionRate * 100.0) / 100.0);
        result.put("overallVerificationRate", Math.round(overallVerificationRate * 100.0) / 100.0);
        
        return result;
    }
}
