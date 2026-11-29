package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectColumnService implements CreateProjectColumnUseCase, GetProjectColumnUseCase,
        UpdateProjectColumnUseCase, MoveProjectColumnUseCase, DeleteProjectColumnUseCase {
    private final ProjectColumnRepositoryPort columns;
    private final ProjectRepositoryPort projects;
    private final TaskRepositoryPort tasks;

    @Override
    public ProjectColumn create(ProjectColumn column) {
        if (column == null) throw new IllegalArgumentException("La columna es obligatoria");
        if (column.getId() != null) throw new IllegalArgumentException("Una columna nueva no puede tener ID");
        requireProject(column.getProjectId());
        int position = columns.findByProjectId(column.getProjectId()).size();
        column.moveTo(position);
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
    public ProjectColumn update(Long projectId, Long columnId, String name, String color) {
        ProjectColumn column = getById(projectId, columnId);
        column.edit(name, color);
        return columns.save(column);
    }

    @Override
    public ProjectColumn move(Long projectId, Long columnId, int positionOrder) {
        ProjectColumn column = getById(projectId, columnId);
        List<ProjectColumn> ordered = new ArrayList<>(columns.findByProjectId(projectId));
        ordered.removeIf(item -> item.getId().equals(columnId));
        if (positionOrder < 0 || positionOrder > ordered.size()) {
            throw new IllegalArgumentException("La posición de la columna está fuera del tablero");
        }
        ordered.add(positionOrder, column);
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
