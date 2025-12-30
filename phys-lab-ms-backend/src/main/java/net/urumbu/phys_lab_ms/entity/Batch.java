package net.urumbu.phys_lab_ms.entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Batches")
@Data
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long batchId;
    private String batchNo;
    private String branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacherId", nullable = false)
    private Teacher teacher;
}