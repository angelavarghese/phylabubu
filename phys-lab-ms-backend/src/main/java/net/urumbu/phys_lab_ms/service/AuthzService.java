package net.urumbu.phys_lab_ms.service;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.AttendanceRecordDto;
import net.urumbu.phys_lab_ms.dto.AttendanceSessionDto;
import net.urumbu.phys_lab_ms.dto.ExperimentRecordDto;
import net.urumbu.phys_lab_ms.dto.NotificationDto;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.Complaint;
import net.urumbu.phys_lab_ms.entity.Notification;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.ComplaintRepository;
import net.urumbu.phys_lab_ms.repository.NotificationRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service("authz")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthzService {

    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final ComplaintRepository complaintRepository;
    private final NotificationRepository notificationRepository;

    public boolean isSelf(Long id, Authentication authentication) {
        return id != null && id.equals(currentUserId(authentication));
    }

    public boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + role.toUpperCase(Locale.ROOT)).equals(a.getAuthority()));
    }

    public Long currentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Number number) {
            return number.longValue();
        }
        if (principal instanceof String principalString) {
            try {
                return Long.valueOf(principalString);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public boolean canAccessStudent(Long studentId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (isStudent(authentication)) {
            return isSelf(studentId, authentication);
        }
        if (!isTeacher(authentication) || studentId == null) {
            return false;
        }
        return studentRepository.findById(studentId)
                .map(Student::getBatch)
                .map(Batch::getBatchId)
                .map(batchId -> canAccessBatch(batchId, authentication))
                .orElse(false);
    }

    public boolean canAccessBatch(Long batchId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (batchId == null) {
            return false;
        }
        Batch batch = batchRepository.findById(batchId).orElse(null);
        if (batch == null) {
            return false;
        }
        if (isTeacher(authentication)) {
            return batch.getTeacher() != null
                    && Objects.equals(batch.getTeacher().getTeacherId(), currentUserId(authentication));
        }
        if (isStudent(authentication)) {
            Long studentId = currentUserId(authentication);
            return studentId != null && studentRepository.findById(studentId)
                    .map(Student::getBatch)
                    .map(StudentBatch -> Objects.equals(StudentBatch.getBatchId(), batchId))
                    .orElse(false);
        }
        return false;
    }

    public Long currentStudentBatchId(Authentication authentication) {
        if (!isStudent(authentication)) {
            return null;
        }
        Long studentId = currentUserId(authentication);
        return studentId == null ? null : studentRepository.findById(studentId)
                .map(Student::getBatch)
                .map(Batch::getBatchId)
                .orElse(null);
    }

    public boolean canAccessSession(Long sessionId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (sessionId == null) {
            return false;
        }
        return sessionRepository.findById(sessionId)
                .map(AttendanceSession::getBatch)
                .map(Batch::getBatchId)
                .map(batchId -> canAccessBatch(batchId, authentication))
                .orElse(false);
    }

    public boolean canManageAttendanceSessions(Collection<AttendanceSessionDto> sessions, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return isTeacher(authentication) && sessions != null && !sessions.isEmpty()
                && sessions.stream().allMatch(session -> session != null
                && canAccessBatch(session.getBatchId(), authentication));
    }

    private boolean studentAndSessionShareBatch(Long studentId, Long sessionId) {
        if (studentId == null || sessionId == null) {
            return false;
        }
        Student student = studentRepository.findById(studentId).orElse(null);
        AttendanceSession session = sessionRepository.findById(sessionId).orElse(null);
        return student != null && student.getBatch() != null
                && session != null && session.getBatch() != null
                && Objects.equals(student.getBatch().getBatchId(), session.getBatch().getBatchId());
    }

    public boolean canListSessions(Long teacherId, Long batchId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (isTeacher(authentication)) {
            return (teacherId == null || isSelf(teacherId, authentication))
                    && (batchId == null || canAccessBatch(batchId, authentication));
        }
        if (isStudent(authentication)) {
            Long ownBatchId = currentStudentBatchId(authentication);
            return ownBatchId != null && teacherId == null
                    && (batchId == null || Objects.equals(batchId, ownBatchId));
        }
        return false;
    }

    public boolean canReadAttendanceQuery(Long studentId, Long sessionId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (studentId != null && sessionId != null
                && !studentAndSessionShareBatch(studentId, sessionId)) {
            return false;
        }
        if (isStudent(authentication)) {
            return sessionId == null && (studentId == null || isSelf(studentId, authentication));
        }
        if (isTeacher(authentication)) {
            return (studentId == null || canAccessStudent(studentId, authentication))
                    && (sessionId == null || canAccessSession(sessionId, authentication));
        }
        return false;
    }

    public boolean canManageAttendanceRecords(Collection<AttendanceRecordDto> records, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return isTeacher(authentication) && records != null && !records.isEmpty()
                && records.stream().allMatch(record -> record != null
                && canAccessSession(record.getSessionId(), authentication)
                && canAccessStudent(record.getStudentId(), authentication)
                && studentAndSessionShareBatch(record.getStudentId(), record.getSessionId()));
    }

    public boolean canAccessAttendanceRecord(AttendanceRecordDto record, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return record != null
                && canAccessStudent(record.getStudentId(), authentication)
                && canAccessSession(record.getSessionId(), authentication)
                && studentAndSessionShareBatch(record.getStudentId(), record.getSessionId());
    }

    public boolean canReadExperimentQuery(Long studentId, Long sessionId, Authentication authentication) {
        return canReadAttendanceQuery(studentId, sessionId, authentication);
    }

    public boolean canManageExperimentRecord(ExperimentRecordDto record, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return isTeacher(authentication) && record != null
                && canAccessSession(record.getSessionId(), authentication)
                && canAccessStudent(record.getStudentId(), authentication)
                && studentAndSessionShareBatch(record.getStudentId(), record.getSessionId());
    }

    public boolean canAccessExperimentRecord(ExperimentRecordDto record, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return record != null
                && canAccessStudent(record.getStudentId(), authentication)
                && canAccessSession(record.getSessionId(), authentication)
                && studentAndSessionShareBatch(record.getStudentId(), record.getSessionId());
    }

    public boolean canManageExperimentRecords(Collection<ExperimentRecordDto> records, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return isTeacher(authentication) && records != null && !records.isEmpty()
                && records.stream().allMatch(record -> canManageExperimentRecord(record, authentication));
    }

    public boolean canCreateComplaint(Long studentId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (isStudent(authentication)) {
            return isSelf(studentId, authentication);
        }
        return isTeacher(authentication) && canAccessStudent(studentId, authentication);
    }

    public boolean canManageComplaint(Long complaintId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (!isTeacher(authentication) || complaintId == null) {
            return false;
        }
        return complaintRepository.findById(complaintId)
                .map(Complaint::getStudent)
                .map(Student::getStudentId)
                .map(studentId -> canAccessStudent(studentId, authentication))
                .orElse(false);
    }

    public boolean canReadComplaint(Long studentId, Authentication authentication) {
        return canAccessStudent(studentId, authentication);
    }

    public boolean canAccessNotification(Long notificationId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (notificationId == null || currentUserId(authentication) == null) {
            return false;
        }
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null || !Objects.equals(notification.getRecipientId(), currentUserId(authentication))) {
            return false;
        }
        return isAllowedNotificationType(notification.getType(), authentication);
    }

    public boolean canAccessRecipient(Long recipientId, Authentication authentication) {
        return isStaff(authentication) || isSelf(recipientId, authentication);
    }

    public boolean canListNotifications(Long recipientId, Authentication authentication) {
        return isStaff(authentication) || recipientId == null || isSelf(recipientId, authentication);
    }

    public boolean canReadNotification(NotificationDto notification, Authentication authentication) {
        return notification != null && (isStaff(authentication)
                || (isSelf(notification.getRecipientId(), authentication)
                && isAllowedNotificationType(notification.getType(), authentication)));
    }

    public boolean canClearNotifications(Long recipientId, Authentication authentication) {
        return canAccessRecipient(recipientId, authentication);
    }

    public List<String> allowedNotificationTypes(Authentication authentication) {
        // The legacy notification table has no recipient role, so restrict types to prevent cross-role ID collisions.
        if (isStudent(authentication)) {
            return List.of("EXPERIMENT_ASSIGNED", "LAB_TEST_SCHEDULED");
        }
        if (isTeacher(authentication)) {
            return List.of("EXPERIMENT_COMPLETED");
        }
        return List.of();
    }

    private boolean isAllowedNotificationType(String type, Authentication authentication) {
        return type != null && allowedNotificationTypes(authentication).contains(type);
    }

    public boolean canCreateCalendarEvent(Long batchId, Authentication authentication) {
        return batchId != null && (isStaff(authentication) || isTeacher(authentication))
                && canAccessBatch(batchId, authentication);
    }

    public boolean canAccessCalendarEvents(Long batchId, Long teacherId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        if (isStudent(authentication)) {
            Long ownBatchId = currentStudentBatchId(authentication);
            return ownBatchId != null && teacherId == null
                    && (batchId == null || Objects.equals(batchId, ownBatchId));
        }
        return isTeacher(authentication)
                && (teacherId == null || isSelf(teacherId, authentication))
                && (batchId == null || canAccessBatch(batchId, authentication));
    }

    public boolean canAccessCalendarIdentity(Long userId, String role, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        return role != null && role.equalsIgnoreCase(currentRole(authentication))
                && isSelf(userId, authentication);
    }

    public boolean canAccessTeacher(Long teacherId, Authentication authentication) {
        return isStaff(authentication) || (isTeacher(authentication) && isSelf(teacherId, authentication));
    }

    public boolean isStaff(Authentication authentication) {
        return hasRole(authentication, "STAFF");
    }

    public boolean isTeacher(Authentication authentication) {
        return hasRole(authentication, "TEACHER");
    }

    public boolean isStudent(Authentication authentication) {
        return hasRole(authentication, "STUDENT");
    }

    private String currentRole(Authentication authentication) {
        if (isStaff(authentication)) {
            return "staff";
        }
        if (isTeacher(authentication)) {
            return "teacher";
        }
        if (isStudent(authentication)) {
            return "student";
        }
        return "";
    }
}
