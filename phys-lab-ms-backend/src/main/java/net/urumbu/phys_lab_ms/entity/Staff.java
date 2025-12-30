package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Staff")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "staffId")
    private Long staffId;

    @Column(name = "staffName", nullable = false)
    private String staffName;

    @Column(name = "staffEmail", nullable = false)
    private String staffEmail;

    @Column(name = "password")
    private String password;
}
