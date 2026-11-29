package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.ProjectColumn;

public interface UpdateProjectColumnUseCase {
    ProjectColumn update(Long projectId, Long columnId, String name, String color);
}
