package net.urumbu.phys_lab_ms.controller;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.CalendarEventDto;
import net.urumbu.phys_lab_ms.service.CalendarEventService;
import net.urumbu.phys_lab_ms.service.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarEventController {
    
    private final CalendarEventService calendarEventService;
    private final GoogleCalendarService googleCalendarService;
    
    @PostMapping("/lab-test")
    public ResponseEntity<?> createLabTest(@RequestBody CalendarEventDto eventDto) {
        try {
            CalendarEventDto createdEvent = calendarEventService.createLabTestEvent(eventDto);
            return ResponseEntity.ok(createdEvent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to create lab test event",
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/events")
    public ResponseEntity<List<CalendarEventDto>> getEvents(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long teacherId
    ) {
        if (batchId != null) {
            return ResponseEntity.ok(calendarEventService.getEventsForBatch(batchId));
        } else if (teacherId != null) {
            return ResponseEntity.ok(calendarEventService.getEventsForTeacher(teacherId));
        }
        return ResponseEntity.badRequest().build();
    }
    
    @GetMapping("/token-status")
    public ResponseEntity<Map<String, Boolean>> checkTokenStatus(
            @RequestParam Long userId,
            @RequestParam String role
    ) {
        boolean hasToken = googleCalendarService.hasValidToken(userId, role);
        return ResponseEntity.ok(Map.of("hasValidToken", hasToken));
    }
}
