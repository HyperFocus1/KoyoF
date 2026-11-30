package com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace;
import com.koyof.KoyoTask.domain.model.Project;

public record ProjectResponse(Long id, Long userId, String title, String description) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getId(), project.getUserId(), project.getTitle(), project.getDescription());
    }
}
