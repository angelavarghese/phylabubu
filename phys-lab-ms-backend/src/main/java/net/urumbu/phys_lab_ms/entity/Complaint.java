package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Complaints")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "complaintId")
    private Long complaintId;

//    @MapsId("studentId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "studentId", nullable = false)
    private Student student;


//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "sessionId", nullable = false)
//    private AttendanceSession attendanceSession;

    @Column(name = "apparatusName")
    private String apparatusName;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "complaintDate")
    private LocalDateTime complaintDate;

    @Column(name = "status")
    private String status; // pending or resolved

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolvedBy")
    private Staff resolvedBy;
}
