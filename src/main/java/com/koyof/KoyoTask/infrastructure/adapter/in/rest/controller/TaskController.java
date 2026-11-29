package com.koyof.KoyoTask.infrastructure.adapter.in.rest.controller;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;

@RestController
@RequestMapping("/v1/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final CreateTaskUseCase createTask;
    private final GetTaskUseCase getTask;
    private final UpdateTaskUseCase updateTask;
    private final MoveTaskUseCase moveTask;
    private final CompleteTaskUseCase completeTask;
    private final ReopenTaskUseCase reopenTask;
    private final DeleteTaskUseCase deleteTask;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        Task saved = createTask.create(request.toDomain());
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(TaskResponse.from(saved));
    }

    @GetMapping
    public List<TaskResponse> list(@RequestParam("projectId") @Positive Long projectId) {
        return getTask.findByProjectId(projectId).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{taskId}")
    public TaskResponse get(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(getTask.getById(taskId));
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(@PathVariable("taskId") @Positive Long taskId, @Valid @RequestBody UpdateTaskRequest request) {
        return TaskResponse.from(updateTask.update(taskId, request.title(), request.description(), request.priority()));
    }

    @PatchMapping("/{taskId}/position")
    public TaskResponse move(@PathVariable("taskId") @Positive Long taskId, @Valid @RequestBody MoveTaskRequest request) {
        return TaskResponse.from(moveTask.move(taskId, request.columnId(), request.positionOrder()));
    }

    @PostMapping("/{taskId}/complete")
    public TaskResponse complete(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(completeTask.complete(taskId));
    }

    @PostMapping("/{taskId}/reopen")
    public TaskResponse reopen(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(reopenTask.reopen(taskId));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable("taskId") @Positive Long taskId) {
        deleteTask.delete(taskId);
        return ResponseEntity.noContent().build();
    }
}
