package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Project;

public interface UpdateProjectUseCase {
    Project update(Long projectId, String title, String description);
}
