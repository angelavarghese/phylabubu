package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Teachers")
@Builder
public class Teacher {
    // Teacher (teacher_id, teacher_name, dept, teacher_email)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacherId", nullable = false)
    public Long teacherId; // PK
    @Column(name = "teacherName", nullable = false)
    private String teacherName;
    @Column(name = "teacherEmail", nullable = false)
    private String teacherEmail; // PK
    @Column(name = "dept", nullable = false)
    private String dept;

    @Column(name = "password")
    private String password;

}
