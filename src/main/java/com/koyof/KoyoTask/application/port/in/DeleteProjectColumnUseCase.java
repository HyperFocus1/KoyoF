package com.koyof.KoyoTask.application.port.in;

public interface DeleteProjectColumnUseCase {
    void delete(Long projectId, Long columnId);
}
