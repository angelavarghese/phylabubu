package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Students")
@Builder
public class Student {
     // Student (student_id, student_name, usn, student_email,
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "studentId")
    private long studentId; // PK

    @Column(name = "studentName")
    private String studentName;

    @Column(name = "studentEmail")
    private String studentEmail; // PK

    @Column(name = "studentUsn")
    private String usn; // PK

    @Column(name = "studentSet")
    private Integer studentSet;

    @Column(name = "password")
    private String password;

    // add FK batch_id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batchId", nullable = false)
    private Batch batch;
}
