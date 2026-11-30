package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.Project;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService implements CreateProjectUseCase, GetProjectUseCase, UpdateProjectUseCase, DeleteProjectUseCase {
    private final ProjectRepositoryPort projects;
    private final ProjectColumnRepositoryPort columns;
    private final TaskRepositoryPort tasks;
    private final GetUserUseCase users;

    @Override
    public Project create(Project project) {
        if (project == null) throw new IllegalArgumentException("El proyecto es obligatorio");
        if (project.getId() != null) throw new IllegalArgumentException("Un proyecto nuevo no puede tener ID");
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
    @Transactional(readOnly = true)
    public boolean existsByUserId(Long userId) {
        return projects.existsByUserId(userId);
    }

    @Override
    public Project update(Long projectId, String title, String description) {
        Project project = getById(projectId);
        project.edit(title, description);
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
