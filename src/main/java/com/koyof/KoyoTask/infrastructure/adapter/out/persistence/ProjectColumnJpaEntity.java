package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_column", indexes = @Index(name = "idx_columns_project_position", columnList = "project_id,position_x"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectColumnJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpaEntity project;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 7)
    private String color;
    @Column(name = "position_x", nullable = false)
    private int positionX;
}
