package net.urumbu.phys_lab_ms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Experiments_List")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperimentList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expId")
    private Long expId;

    @Column(name = "expName")
    private String expName;

    @Column(name = "expDescription", columnDefinition = "text")
    private String description;
    @Column(name = "videoLink")
    private String videoLink;

    @Column(name = "apparatusList", columnDefinition = "text")
    private String apparatusList;

    @Column(name = "expSet")
    private Integer expSet;
}
