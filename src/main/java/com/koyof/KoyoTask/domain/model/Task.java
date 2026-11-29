package com.koyof.KoyoTask.domain.model;

import com.koyof.KoyoTask.domain.exception.DomainConflictException;
import com.koyof.KoyoTask.domain.exception.TaskValidationException;
import com.koyof.KoyoTask.utils.CodeGenerator;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Task {
    public static final double DEFAULT_POSITION = 100.0;
    public static final int MAX_TITLE = 255;
    public static final int MAX_DESCRIPTION = 4000;
    @EqualsAndHashCode.Include
    private final Long id;
    private final Long projectId;
    private Long columnId;
    private final Long userId;
    private String code;
    private String title;
    private String description;
    private Double positionY;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    @Builder
    private Task(Long id, Long projectId, Long columnId, Long userId, String code,
                 String title, String description, Double positionY, TaskStatus status,
                 TaskPriority priority, LocalDateTime createdAt, LocalDateTime completedAt) {
        if (id != null && id <= 0) throw new IllegalArgumentException("El ID de la tarea debe ser positivo");
        if (projectId == null || projectId <= 0) throw new IllegalArgumentException("El proyecto debe ser un ID positivo");
        if (columnId == null || columnId <= 0) throw new IllegalArgumentException("La columna debe ser un ID positivo");
        if (userId == null || userId <= 0) throw new IllegalArgumentException("El usuario debe ser un ID positivo");
        if (positionY != null && (!Double.isFinite(positionY) || positionY <= 0)) {
            throw new IllegalArgumentException("La posición de la tarea debe ser positiva y finita");
        }
        this.id = id;
        this.projectId = projectId;
        this.columnId = columnId;
        this.userId = userId;
        this.code = code;
        this.positionY = positionY;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        edit(title, description);
        initDefaults();
    }

    public void initDefaults() {
        if (priority == null) priority = TaskPriority.LOW;
        if (positionY == null) positionY = DEFAULT_POSITION;
        if (status == null) status = TaskStatus.PENDING;
        if (createdAt == null) createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        if (code == null) code = CodeGenerator.generate();
    }

    public void edit(String title, String description) {
        String cleanTitle = title == null ? null : title.trim();
        String cleanDescription = description == null || description.isBlank() ? null : description.trim();
        Map<String, String> errors = new LinkedHashMap<>();
        if (cleanTitle == null || cleanTitle.isBlank()) {
            errors.put("title", "El título de la tarea es obligatorio");
        } else if (cleanTitle.length() > MAX_TITLE) {
            errors.put("title", "El título de la tarea no puede superar " + MAX_TITLE + " caracteres");
        }
        if (cleanDescription != null && cleanDescription.length() > MAX_DESCRIPTION) {
            errors.put("description", "La descripción no puede superar " + MAX_DESCRIPTION + " caracteres");
        }
        if (!errors.isEmpty()) {
            throw new TaskValidationException(errors);
        }
        this.title = cleanTitle;
        this.description = cleanDescription;
    }

    public void complete() {
        if (status == TaskStatus.COMPLETED) throw new DomainConflictException("La tarea ya está completada");
        status = TaskStatus.COMPLETED;
        completedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void reopen() {
        if (status == TaskStatus.PENDING) throw new DomainConflictException("La tarea ya está abierta");
        status = TaskStatus.PENDING;
        completedAt = null;
    }

    public void changePriority(TaskPriority priority) {
        if (priority == null) throw new IllegalArgumentException("La prioridad es obligatoria");
        this.priority = priority;
    }

    public void moveTo(Long columnId, List<Double> sortedPositions, int positionOrder) {
        if (columnId == null || columnId <= 0) throw new IllegalArgumentException("La columna debe ser un ID positivo");
        double position = TaskPositioning.positionAt(sortedPositions, positionOrder);
        this.columnId = columnId;
        this.positionY = position;
    }
}
