package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentRecordId implements Serializable {
    @Column(name = "session_id")
    private Long sessionId;
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "exp_id")
    private Long expId;
}
