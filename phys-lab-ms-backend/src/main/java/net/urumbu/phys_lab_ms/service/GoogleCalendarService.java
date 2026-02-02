package net.urumbu.phys_lab_ms.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventAttendee;
import com.google.api.services.calendar.model.EventDateTime;
import lombok.RequiredArgsConstructor;
import net.urumbu.phys_lab_ms.entity.UserCalendarToken;
import net.urumbu.phys_lab_ms.repository.UserCalendarTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoogleCalendarService {
    
    private static final String APPLICATION_NAME = "Physics Lab Management System";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    
    private final UserCalendarTokenRepository tokenRepository;
    
    public String createLabTestEvent(Long teacherId, String title, String description,
                                    LocalDateTime startDateTime, LocalDateTime endDateTime,
                                    List<String> studentEmails) throws Exception {
        
        // Get teacher's OAuth token
        UserCalendarToken teacherToken = tokenRepository.findByUserIdAndRole(teacherId, "teacher")
            .orElseThrow(() -> new RuntimeException("Teacher has not authorized calendar access. Please re-authenticate via Google OAuth."));
        
        // Check if token is expired
        if (teacherToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Calendar access token has expired. Please re-authenticate.");
        }
        
        // Build Calendar service
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        
        GoogleCredential credential = new GoogleCredential().setAccessToken(teacherToken.getAccessToken());
        
        Calendar service = new Calendar.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
            .setApplicationName(APPLICATION_NAME)
            .build();
        
        // Create event
        Event event = new Event()
            .setSummary(title)
            .setDescription(description);
        
        // Set start and end times
        DateTime startDateTimeGmt = new DateTime(
            java.util.Date.from(startDateTime.atZone(ZoneId.systemDefault()).toInstant())
        );
        EventDateTime start = new EventDateTime()
            .setDateTime(startDateTimeGmt)
            .setTimeZone("Asia/Kolkata");
        event.setStart(start);
        
        DateTime endDateTimeGmt = new DateTime(
            java.util.Date.from(endDateTime.atZone(ZoneId.systemDefault()).toInstant())
        );
        EventDateTime end = new EventDateTime()
            .setDateTime(endDateTimeGmt)
            .setTimeZone("Asia/Kolkata");
        event.setEnd(end);
        
        // Add attendees
        List<EventAttendee> attendees = studentEmails.stream()
            .map(email -> new EventAttendee().setEmail(email))
            .collect(Collectors.toList());
        event.setAttendees(attendees);
        
        // Send email invitations
        event.set("sendUpdates", "all");
        
        // Insert event
        String calendarId = "primary";
        event = service.events().insert(calendarId, event)
            .setSendUpdates("all")
            .execute();
        
        return event.getId();
    }
    
    public boolean hasValidToken(Long userId, String role) {
        return tokenRepository.findByUserIdAndRole(userId, role)
            .map(token -> token.getExpiresAt().isAfter(LocalDateTime.now()))
            .orElse(false);
    }
}
