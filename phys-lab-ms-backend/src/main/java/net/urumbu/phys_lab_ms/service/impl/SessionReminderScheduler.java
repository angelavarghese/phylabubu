package net.urumbu.phys_lab_ms.scheduler;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.entity.AttendanceSession;
import net.urumbu.phys_lab_ms.repository.AttendanceSessionRepository;
import net.urumbu.phys_lab_ms.service.AttendanceSessionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SessionReminderScheduler {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceSessionService sessionService;

    // Run every hour at the top of the hour
    @Scheduled(cron = "0 0 * * * *")
    public void checkAndSendReminders() {
        List<AttendanceSession> sessions = sessionRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (AttendanceSession session : sessions) {
            if (session.getSessionDate() == null || session.getEndTime() == null) continue;

            LocalDateTime sessionEndDateTime = LocalDateTime.of(session.getSessionDate(), session.getEndTime());
            LocalDateTime reminderTime = sessionEndDateTime.plusHours(48);

            // Check if the 48-hour mark fell within the last hour
            // This ensures we send the reminder exactly once (assuming the scheduler runs hourly)
            if (reminderTime.isAfter(now.minusHours(1)) && reminderTime.isBefore(now)) {
                if (session.getBatch() != null) {
                    System.out.println("Sending automatic next-session reminders for Batch ID: " + session.getBatch().getBatchId());
                    sessionService.sendNextSessionReminders(session.getBatch().getBatchId());
                }
            }
        }
    }
}