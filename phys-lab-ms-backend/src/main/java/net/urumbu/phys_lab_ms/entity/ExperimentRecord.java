package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Experiment_Records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperimentRecord {

    @EmbeddedId
    private ExperimentRecordId id;

    @MapsId("sessionId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AttendanceSession attendanceSession;

    @MapsId("studentId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @MapsId("expId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exp_id", nullable = false)
    private ExperimentList experimentList;

    @Column(name = "status")
    private String status; // COMPLETED or PENDING

    @Column(name = "score")
    private Integer score; // Score given by teacher (e.g., 0-30)

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private java.time.LocalDateTime verifiedAt;


}
