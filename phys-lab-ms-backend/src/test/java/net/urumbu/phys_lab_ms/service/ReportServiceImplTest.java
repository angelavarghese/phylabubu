package net.urumbu.phys_lab_ms.service;

import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.ExperimentRecord;
import net.urumbu.phys_lab_ms.repository.AttendanceRecordRepository;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.ExperimentRecordRepository;
import net.urumbu.phys_lab_ms.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportServiceImplTest {

    private static final Long SESSION_ID = 17L;
    private static final List<ExperimentRecord> RECORDS = List.of(
            record("COMPLETED"),
            record("VERIFIED"),
            record("PENDING"),
            record("UNASSIGNED"));

    @Test
    void getSessionAnalytics_countsUnassignedAlongsideExistingStatuses() {
        AttendanceSessionRepository sessions = mock(AttendanceSessionRepository.class);
        AttendanceRecordRepository attendance = mock(AttendanceRecordRepository.class);
        ExperimentRecordRepository experiments = mock(ExperimentRecordRepository.class);
        when(sessions.findById(SESSION_ID)).thenReturn(Optional.of(
                AttendanceSession.builder().sessionId(SESSION_ID).build()));
        when(attendance.findByAttendanceSession_SessionId(SESSION_ID)).thenReturn(List.of());
        when(experiments.findByIdSessionId(SESSION_ID)).thenReturn(RECORDS);

        Map<String, Object> report = new ReportServiceImpl(sessions, attendance, experiments)
                .getSessionAnalytics(SESSION_ID);

        assertEquals(4L, report.get("totalExperiments"));
        assertEquals(1L, report.get("completedRecords"));
        assertEquals(1L, report.get("verifiedRecords"));
        assertEquals(1L, report.get("pendingRecords"));
        assertEquals(1L, report.get("unassignedRecords"));
    }

    @Test
    void getBatchAnalytics_countsUnassignedAlongsideExistingStatuses() {
        AttendanceSessionRepository sessions = mock(AttendanceSessionRepository.class);
        AttendanceRecordRepository attendance = mock(AttendanceRecordRepository.class);
        ExperimentRecordRepository experiments = mock(ExperimentRecordRepository.class);
        when(sessions.findByBatch_BatchId(1L)).thenReturn(List.of(
                AttendanceSession.builder().sessionId(SESSION_ID).build()));
        when(attendance.findByAttendanceSession_SessionId(SESSION_ID)).thenReturn(List.of());
        when(experiments.findByIdSessionId(SESSION_ID)).thenReturn(RECORDS);

        Map<String, Object> report = new ReportServiceImpl(sessions, attendance, experiments)
                .getBatchAnalytics(1L);

        assertEquals(4L, report.get("totalExperimentRecords"));
        assertEquals(1L, report.get("totalCompleted"));
        assertEquals(1L, report.get("totalVerified"));
        assertEquals(1L, report.get("totalPending"));
        assertEquals(1L, report.get("totalUnassigned"));
    }

    private static ExperimentRecord record(String status) {
        return ExperimentRecord.builder().status(status).build();
    }
}
