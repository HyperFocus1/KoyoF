package com.koyof.KoyoTask.infrastructure.adapter.out.persistence;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserJpaEntity user;
    @Column(nullable = false, length = 15)
    private String title;
    @Column(nullable = false, length = 400)
    private String description;
}
