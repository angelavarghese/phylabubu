package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
@Table(name = "Batches")
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "batchId")
    private Long batchId;

    // composite-like fields
    @Column(name = "branch", nullable = false)
    private String branch;
    @Column(name = "sem", nullable = false)
    private Integer sem;
    @Column(name = "batchNo", nullable = false)
    private String batchNo;

    // FK to Teacher
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="teacherId", nullable = false)
    private Teacher teacher;


    public Batch(String branch, Integer sem, String batchNo, Teacher teacher) {
        this.branch = branch;
        this.sem = sem;
        this.batchNo = batchNo;
        this.teacher = teacher;
    }


}
