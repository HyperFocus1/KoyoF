package com.koyof.KoyoTask.application.port.in;

import com.koyof.KoyoTask.domain.model.ProjectColumn;

public interface MoveProjectColumnUseCase {
    ProjectColumn move(Long projectId, Long columnId, int positionOrder);
}
