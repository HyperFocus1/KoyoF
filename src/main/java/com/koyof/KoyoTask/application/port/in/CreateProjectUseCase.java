package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.Project;

public interface CreateProjectUseCase {
    Project create(Project project);
}
