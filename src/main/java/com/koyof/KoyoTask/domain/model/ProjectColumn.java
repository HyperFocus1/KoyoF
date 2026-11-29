package com.koyof.KoyoTask.domain.model;

import com.koyof.KoyoTask.domain.exception.DomainException;
import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Getter
public class ProjectColumn {
    public static final String DEFAULT_COLOR = "#64748b";
    public static final int MAX_NAME = 100;
    private final Long id;
    private final Long projectId;
    private String name;
    private String color;
    private int positionY;

    @Builder
    private ProjectColumn(Long id, Long projectId, String name, String color, int positionY) {
        if (id != null && id <= 0) throw new DomainException("El ID de la columna debe ser positivo");
        if (projectId == null || projectId <= 0) throw new DomainException("El proyecto debe ser un ID positivo");
        this.id = id;
        this.projectId = projectId;
        edit(name, color);
        moveTo(positionY);
    }

    public static List<ProjectColumn> defaultsFor(Long projectId) {
        return List.of(
                ProjectColumn.builder().projectId(projectId).name("Por hacer").color("#64748b").positionY(0).build(),
                ProjectColumn.builder().projectId(projectId).name("En progreso").color("#3b82f6").positionY(1).build(),
                ProjectColumn.builder().projectId(projectId).name("En revisión").color("#f59e0b").positionY(2).build(),
                ProjectColumn.builder().projectId(projectId).name("Finalizado").color("#22c55e").positionY(3).build());
    }

    public void edit(String name, String color) {
        if (name == null || name.isBlank()) throw new DomainException("El nombre de la columna es obligatorio");
        String cleanName = name.trim();
        if (cleanName.length() > MAX_NAME) {
            throw new DomainException("El nombre de la columna no puede superar " + MAX_NAME + " caracteres");
        }
        String cleanColor = color == null || color.isBlank() ? DEFAULT_COLOR : color.trim();
        if (!cleanColor.matches("#[0-9a-fA-F]{6}")) throw new DomainException("El color debe tener el formato #RRGGBB");
        this.name = cleanName;
        this.color = cleanColor;
    }

    public void moveTo(int positionY) {
        if (positionY < 0) throw new DomainException("La posición no puede ser negativa");
        this.positionY = positionY;
    }
}
