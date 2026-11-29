package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import jakarta.persistence.*;
import lombok.*;
import com.koyof.KoyoTask.domain.model.TaskStatus;
import com.koyof.KoyoTask.domain.model.TaskPriority;
import java.time.LocalDateTime;

@Entity
@Table(name = "task", indexes = {@Index(name = "idx_tasks_project", columnList = "project_id"), @Index(name = "idx_tasks_column_position", columnList = "column_id,position_y")})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpaEntity project;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "column_id", nullable = false)
    private ProjectColumnJpaEntity column;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private UserJpaEntity user;
    @Column(nullable = false, unique = true, length = 6)
    private String code;
    @Column(nullable = false, length = 255)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority;
    @Column(name = "position_y", nullable = false)
    private Double positionY;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}
