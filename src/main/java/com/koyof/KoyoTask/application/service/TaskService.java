package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService implements CreateTaskUseCase, GetTaskUseCase, UpdateTaskUseCase,
        MoveTaskUseCase, CompleteTaskUseCase, ReopenTaskUseCase, DeleteTaskUseCase {
    private final TaskRepositoryPort tasks;
    private final ProjectRepositoryPort projects;
    private final ProjectColumnRepositoryPort columns;
    private final GetUserUseCase users;

    @Override
    public Task create(Task task) {
        if (task == null) throw new IllegalArgumentException("La tarea es obligatoria");
        if (task.getId() != null) throw new IllegalArgumentException("Una tarea nueva no puede tener ID");
        requireProject(task.getProjectId());
        requireColumn(task.getProjectId(), task.getColumnId());
        users.getById(task.getUserId());
        List<Double> positions = tasks.findByColumnId(task.getColumnId()).stream().map(Task::getPositionY).toList();
        task.moveTo(task.getColumnId(), positions, positions.size());
        return tasks.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Task getById(Long taskId) {
        return tasks.findById(taskId).orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findByProjectId(Long projectId) {
        requireProject(projectId);
        return tasks.findByProjectId(projectId);
    }

    @Override
    public Task update(Long taskId, String title, String description, TaskPriority priority) {
        Task task = getById(taskId);
        task.edit(title, description);
        if (priority != null) task.changePriority(priority);
        return tasks.save(task);
    }

    @Override
    public Task move(Long taskId, Long columnId, int positionOrder, TaskStatus status) {
        Task task = getById(taskId);
        requireColumn(task.getProjectId(), columnId);
        List<Double> positions = tasks.findByColumnId(columnId).stream()
                .filter(other -> !other.getId().equals(taskId))
                .map(Task::getPositionY).toList();
        task.moveTo(columnId, positions, positionOrder);
        if (status != null && status != task.getStatus()) {
            if (status == TaskStatus.COMPLETED) task.complete();
            else task.reopen();
        }
        return tasks.save(task);
    }

    @Override
    public Task complete(Long taskId) {
        Task task = getById(taskId);
        task.complete();
        return tasks.save(task);
    }

    @Override
    public Task reopen(Long taskId) {
        Task task = getById(taskId);
        task.reopen();
        return tasks.save(task);
    }

    @Override
    public void delete(Long taskId) {
        getById(taskId);
        tasks.deleteById(taskId);
    }

    private void requireProject(Long projectId) {
        projects.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("el proyecto", projectId));
    }

    private void requireColumn(Long projectId, Long columnId) {
        ProjectColumn column = columns.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("la columna", columnId));
        if (!column.getProjectId().equals(projectId)) throw new IllegalArgumentException("La columna no pertenece al proyecto de la tarea");
    }
}
