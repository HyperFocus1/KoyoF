package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.ProjectColumn;

public interface CreateProjectColumnUseCase {
    ProjectColumn create(ProjectColumn column);
}
