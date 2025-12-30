package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "Attendance_Sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sessionId;
    
    @ManyToOne
    @JoinColumn(name = "batchId") // FK
    private Batch batch;
    
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
}