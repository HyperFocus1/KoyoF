package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.command.*;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.Project;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional
public class ProjectService implements CreateProjectUseCase, GetProjectUseCase, UpdateProjectUseCase, DeleteProjectUseCase {
    private final ProjectRepositoryPort projects;
    private final ProjectColumnRepositoryPort columns;
    private final TaskRepositoryPort tasks;
    private final GetUserUseCase users;

    @Override
    public Project create(CreateProjectCommand command) {
        Project project = Project.builder().userId(command.userId())
                .title(command.title()).description(command.description()).build();
        users.getById(project.getUserId());
        Project saved = projects.save(project);
        ProjectColumn.defaultsFor(saved.getId()).forEach(columns::save);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Project getById(Long projectId) {
        return projects.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("el proyecto", projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> findByUserId(Long userId) {
        users.getById(userId);
        return projects.findByUserId(userId);
    }

    @Override
    public Project update(UpdateProjectCommand command) {
        Project project = getById(command.projectId());
        project.edit(command.title(), command.description());
        return projects.save(project);
    }

    @Override
    public void delete(Long projectId) {
        getById(projectId);
        if (tasks.existsByProjectId(projectId)) {
            throw new DomainConflictException("Primero elimina las tareas del proyecto");
        }
        columns.deleteByProjectId(projectId);
        projects.deleteById(projectId);
    }
}
