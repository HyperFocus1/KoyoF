package com.koyof.KoyoTask.infrastructure.security;

import com.koyof.KoyoTask.application.port.out.ProjectRepositoryPort;
import com.koyof.KoyoTask.application.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("resourceAuthorization")
@RequiredArgsConstructor
public class ResourceAuthorizationService {
    private final ProjectRepositoryPort projects;
    private final TaskRepositoryPort tasks;

    public boolean ownsProject(Long projectId, Authentication authentication) {
        Long userId = principalId(authentication);
        return userId != null && projectId != null
                && projects.findById(projectId).map(project -> userId.equals(project.getUserId())).orElse(false);
    }

    public boolean ownsTask(Long taskId, Authentication authentication) {
        Long userId = principalId(authentication);
        return userId != null && taskId != null && tasks.findById(taskId)
                .flatMap(task -> projects.findById(task.getProjectId()))
                .map(project -> userId.equals(project.getUserId()))
                .orElse(false);
    }

    private Long principalId(Authentication authentication) {
        return authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal
                ? principal.getId() : null;
    }
}
