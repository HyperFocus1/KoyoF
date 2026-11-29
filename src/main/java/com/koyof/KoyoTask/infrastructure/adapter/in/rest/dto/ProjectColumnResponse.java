package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto;
import com.koyof.KoyoTask.domain.model.ProjectColumn;

public record ProjectColumnResponse(Long id, Long projectId, String name, String color, int positionY) {
    public static ProjectColumnResponse from(ProjectColumn column) {
        return new ProjectColumnResponse(column.getId(), column.getProjectId(), column.getName(), column.getColor(), column.getPositionY());
    }
}
