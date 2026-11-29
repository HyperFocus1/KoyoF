package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.command.*;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional
public class ProjectColumnService implements CreateProjectColumnUseCase, GetProjectColumnUseCase,
        UpdateProjectColumnUseCase, MoveProjectColumnUseCase, DeleteProjectColumnUseCase {
    private final ProjectColumnRepositoryPort columns;
    private final ProjectRepositoryPort projects;
    private final TaskRepositoryPort tasks;

    @Override
    public ProjectColumn create(CreateProjectColumnCommand command) {
        requireProject(command.projectId());
        int position = columns.findByProjectId(command.projectId()).size();
        ProjectColumn column = ProjectColumn.builder().projectId(command.projectId())
                .name(command.name()).color(command.color()).positionY(position).build();
        return columns.save(column);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectColumn getById(Long projectId, Long columnId) {
        requireProject(projectId);
        return columns.findById(columnId)
                .filter(column -> column.getProjectId().equals(projectId))
                .orElseThrow(() -> new ResourceNotFoundException("la columna", columnId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectColumn> findByProjectId(Long projectId) {
        requireProject(projectId);
        return columns.findByProjectId(projectId);
    }

    @Override
    public ProjectColumn update(UpdateProjectColumnCommand command) {
        ProjectColumn column = getById(command.projectId(), command.columnId());
        column.edit(command.name(), command.color());
        return columns.save(column);
    }

    @Override
    public ProjectColumn move(MoveProjectColumnCommand command) {
        ProjectColumn column = getById(command.projectId(), command.columnId());
        List<ProjectColumn> ordered = new ArrayList<>(columns.findByProjectId(command.projectId()));
        ordered.removeIf(item -> item.getId().equals(command.columnId()));
        if (command.positionOrder() < 0 || command.positionOrder() > ordered.size()) {
            throw new DomainException("La posición de la columna está fuera del tablero");
        }
        ordered.add(command.positionOrder(), column);
        reorder(ordered);
        return column;
    }

    @Override
    public void delete(Long projectId, Long columnId) {
        getById(projectId, columnId);
        if (tasks.existsByColumnId(columnId)) throw new DomainConflictException("Primero mueve o elimina las tareas de la columna");
        columns.deleteById(columnId);
        reorder(columns.findByProjectId(projectId));
    }

    private void reorder(List<ProjectColumn> ordered) {
        for (int i = 0; i < ordered.size(); i++) {
            ProjectColumn column = ordered.get(i);
            column.moveTo(i);
            columns.save(column);
        }
    }

    private void requireProject(Long projectId) {
        projects.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("el proyecto", projectId));
    }
}
