package com.koyof.KoyoTask.application.service;
import com.koyof.KoyoTask.application.command.*;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.application.port.out.*;
import com.koyof.KoyoTask.domain.exception.*;
import com.koyof.KoyoTask.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional
public class TaskService implements CreateTaskUseCase, GetTaskUseCase, UpdateTaskUseCase,
        MoveTaskUseCase, CompleteTaskUseCase, ReopenTaskUseCase, DeleteTaskUseCase {
    private final TaskRepositoryPort tasks;
    private final ProjectRepositoryPort projects;
    private final ProjectColumnRepositoryPort columns;
    private final GetUserUseCase users;

    @Override
    public Task create(CreateTaskCommand command) {
        Task task = Task.builder().projectId(command.projectId()).columnId(command.columnId())
                .userId(command.userId()).title(command.title()).description(command.description())
                .priority(command.priority()).build();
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
    public Task update(UpdateTaskCommand command) {
        Task task = getById(command.taskId());
        task.edit(command.title(), command.description());
        if (command.priority() != null) task.changePriority(command.priority());
        return tasks.save(task);
    }

    @Override
    public Task move(MoveTaskCommand command) {
        Task task = getById(command.taskId());
        requireColumn(task.getProjectId(), command.columnId());
        List<Double> positions = tasks.findByColumnId(command.columnId()).stream()
                .filter(other -> !other.getId().equals(command.taskId()))
                .map(Task::getPositionY).toList();
        task.moveTo(command.columnId(), positions, command.positionOrder());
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
        if (!column.getProjectId().equals(projectId)) throw new DomainException("La columna no pertenece al proyecto de la tarea");
    }
}
