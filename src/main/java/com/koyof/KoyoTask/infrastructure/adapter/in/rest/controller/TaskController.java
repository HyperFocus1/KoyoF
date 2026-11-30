package com.koyof.KoyoTask.infrastructure.adapter.in.rest.controller;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.domain.model.Task;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace.*;
import com.koyof.KoyoTask.infrastructure.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PreAuthorize("@resourceAuthorization.ownsProject(#request.projectId(), authentication)")
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Task saved = createTask.create(request.toDomain(principal.getId()));
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(TaskResponse.from(saved));
    }

    @GetMapping
    @PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
    public List<TaskResponse> list(@RequestParam("projectId") @Positive Long projectId) {
        return getTask.findByProjectId(projectId).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public TaskResponse get(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(getTask.getById(taskId));
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public TaskResponse update(@PathVariable("taskId") @Positive Long taskId, @Valid @RequestBody UpdateTaskRequest request) {
        return TaskResponse.from(updateTask.update(taskId, request.title(), request.description(), request.priority()));
    }

    @PatchMapping("/{taskId}/position")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public TaskResponse move(@PathVariable("taskId") @Positive Long taskId, @Valid @RequestBody MoveTaskRequest request) {
        return TaskResponse.from(moveTask.move(taskId, request.columnId(), request.positionOrder(), request.status()));
    }

    @PostMapping("/{taskId}/complete")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public TaskResponse complete(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(completeTask.complete(taskId));
    }

    @PostMapping("/{taskId}/reopen")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public TaskResponse reopen(@PathVariable("taskId") @Positive Long taskId) {
        return TaskResponse.from(reopenTask.reopen(taskId));
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("@resourceAuthorization.ownsTask(#taskId, authentication)")
    public ResponseEntity<Void> delete(@PathVariable("taskId") @Positive Long taskId) {
        deleteTask.delete(taskId);
        return ResponseEntity.noContent().build();
    }
}
