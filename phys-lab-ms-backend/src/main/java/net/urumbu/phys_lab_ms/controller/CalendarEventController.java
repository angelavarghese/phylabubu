package net.urumbu.phys_lab_ms.controller;

import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.dto.CalendarEventDto;
import net.urumbu.phys_lab_ms.service.AuthzService;
import net.urumbu.phys_lab_ms.service.CalendarEventService;
import net.urumbu.phys_lab_ms.service.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarEventController {
    
    private final CalendarEventService calendarEventService;
    private final GoogleCalendarService googleCalendarService;
    private final AuthzService authz;
    
    @PostMapping("/lab-test")
    @PreAuthorize("@authz.canCreateCalendarEvent(#eventDto.batchId, authentication)")
    public ResponseEntity<CalendarEventDto> createLabTest(@RequestBody CalendarEventDto eventDto) throws Exception {
        return ResponseEntity.ok(calendarEventService.createLabTestEvent(eventDto));
    }
    
    @GetMapping("/events")
    @PreAuthorize("@authz.canAccessCalendarEvents(#batchId, #teacherId, authentication)")
    public ResponseEntity<List<CalendarEventDto>> getEvents(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long teacherId,
            Authentication authentication) {
        if (batchId != null) {
            return ResponseEntity.ok(visibleEvents(
                    calendarEventService.getEventsForBatch(batchId), authentication));
        }
        if (authz.isStudent(authentication)) {
            return ResponseEntity.ok(visibleEvents(
                    calendarEventService.getEventsForBatch(authz.currentStudentBatchId(authentication)),
                    authentication));
        }
        if (authz.isTeacher(authentication)) {
            return ResponseEntity.ok(visibleEvents(
                    calendarEventService.getEventsForTeacher(authz.currentUserId(authentication)),
                    authentication));
        }
        if (teacherId != null) {
            return ResponseEntity.ok(visibleEvents(
                    calendarEventService.getEventsForTeacher(teacherId), authentication));
        }
        return ResponseEntity.ok(visibleEvents(calendarEventService.getAllActiveEvents(), authentication));
    }
    
    @GetMapping("/token-status")
    @PreAuthorize("@authz.canAccessCalendarIdentity(#userId, #role, authentication)")
    public ResponseEntity<Map<String, Boolean>> checkTokenStatus(
            @RequestParam Long userId,
            @RequestParam String role
    ) {
        boolean hasToken = googleCalendarService.hasValidToken(userId, role);
        return ResponseEntity.ok(Map.of("hasValidToken", hasToken));
    }

    private List<CalendarEventDto> visibleEvents(
            List<CalendarEventDto> events,
            Authentication authentication) {
        return events.stream()
                .filter(event -> authz.canAccessBatch(event.getBatchId(), authentication))
                .toList();
    }
}
