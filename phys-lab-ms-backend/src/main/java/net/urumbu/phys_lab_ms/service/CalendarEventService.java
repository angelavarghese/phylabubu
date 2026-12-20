package net.urumbu.phys_lab_ms.service;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.CalendarEventDto;
import net.urumbu.phys_lab_ms.entity.Batch;
import net.urumbu.phys_lab_ms.entity.CalendarEvent;
import net.urumbu.phys_lab_ms.entity.Student;
import net.urumbu.phys_lab_ms.exception.ResourceNotFoundException;
import net.urumbu.phys_lab_ms.repository.BatchRepository;
import net.urumbu.phys_lab_ms.repository.CalendarEventRepository;
import net.urumbu.phys_lab_ms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalendarEventService {
    
    private final CalendarEventRepository calendarEventRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final GoogleCalendarService googleCalendarService;
    private final NotificationService notificationService;
    private final EmailService emailService;
    
    @Transactional
    public CalendarEventDto createLabTestEvent(CalendarEventDto eventDto) throws Exception {
        // Validate batch exists
        Batch batch = batchRepository.findById(eventDto.getBatchId())
            .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + eventDto.getBatchId()));
        Long calendarOwnerId = batch.getTeacher() != null ? batch.getTeacher().getTeacherId() : null;
        if (calendarOwnerId == null) {
            throw new IllegalStateException("Batch has no assigned teacher");
        }
        
        // Get all students in this batch
        List<Student> students = studentRepository.findByBatch(batch);
        List<String> studentEmails = students.stream()
            .map(Student::getStudentEmail)
            .filter(email -> email != null && !email.isEmpty())
            .collect(Collectors.toList());
        
        if (studentEmails.isEmpty()) {
            throw new RuntimeException("No students with valid email addresses found in this batch");
        }
        
        // Create event in Google Calendar
        String googleEventId = googleCalendarService.createLabTestEvent(
            calendarOwnerId,
            eventDto.getTitle(),
            eventDto.getDescription(),
            eventDto.getStartDateTime(),
            eventDto.getEndDateTime(),
            studentEmails
        );
        
        // Save event to database
        CalendarEvent calendarEvent = CalendarEvent.builder()
            .type("LAB_TEST")
            .batchId(eventDto.getBatchId())
            .title(eventDto.getTitle())
            .description(eventDto.getDescription())
            .startDateTime(eventDto.getStartDateTime())
            .endDateTime(eventDto.getEndDateTime())
            .createdByTeacherId(calendarOwnerId)
            .googleEventId(googleEventId)
            .status("ACTIVE")
            .createdAt(LocalDateTime.now())
            .build();
        
        CalendarEvent savedEvent = calendarEventRepository.save(calendarEvent);
        
        // Create notifications for all students
        String dateStr = eventDto.getStartDateTime().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
        String notificationMessage = "Lab Test scheduled: " + eventDto.getTitle() + " on " + dateStr;
        
        students.forEach(student -> {
            notificationService.createNotification(
                student.getStudentId(),
                notificationMessage,
                "LAB_TEST_SCHEDULED"
            );
        });
        
        // Send email notification to batch (Google Calendar already sends invites, this is a backup)
        String emailSubject = "Lab Test Scheduled: " + eventDto.getTitle();
        String emailBody = "Dear Student,\n\n" +
            "A Lab Test has been scheduled:\n\n" +
            "Title: " + eventDto.getTitle() + "\n" +
            "Description: " + (eventDto.getDescription() != null ? eventDto.getDescription() : "N/A") + "\n" +
            "Date & Time: " + dateStr + "\n\n" +
            "You will receive a Google Calendar invitation shortly. Please check your calendar and prepare accordingly.\n\n" +
            "Best regards,\nPhysics Lab Management Team";
        
        students.forEach(student -> {
            if (student.getStudentEmail() != null && !student.getStudentEmail().isEmpty()) {
                try {
                    emailService.sendSimpleMessage(student.getStudentEmail(), emailSubject, emailBody);
                } catch (Exception e) {
                    System.err.println("Failed to send email to " + student.getStudentEmail() + ": " + e.getMessage());
                }
            }
        });
        
        return mapToDto(savedEvent);
    }
    
    public List<CalendarEventDto> getEventsForBatch(Long batchId) {
        return calendarEventRepository.findByBatchIdAndStatus(batchId, "ACTIVE")
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }
    
    public List<CalendarEventDto> getEventsForTeacher(Long teacherId) {
        return calendarEventRepository.findByCreatedByTeacherIdAndStatus(teacherId, "ACTIVE")
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    public List<CalendarEventDto> getAllActiveEvents() {
        return calendarEventRepository.findAll().stream()
            .filter(event -> "ACTIVE".equals(event.getStatus()))
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }
    
    private CalendarEventDto mapToDto(CalendarEvent event) {
        return CalendarEventDto.builder()
            .id(event.getId())
            .type(event.getType())
            .batchId(event.getBatchId())
            .title(event.getTitle())
            .description(event.getDescription())
            .startDateTime(event.getStartDateTime())
            .endDateTime(event.getEndDateTime())
            .createdByTeacherId(event.getCreatedByTeacherId())
            .googleEventId(event.getGoogleEventId())
            .status(event.getStatus())
            .createdAt(event.getCreatedAt())
            .updatedAt(event.getUpdatedAt())
            .build();
    }
}
