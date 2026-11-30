package com.koyof.KoyoTask.infrastructure.adapter.in.rest.controller;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.domain.model.Project;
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
@RequestMapping("/v1/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final CreateProjectUseCase createProject;
    private final GetProjectUseCase getProject;
    private final UpdateProjectUseCase updateProject;
    private final DeleteProjectUseCase deleteProject;
    private final GetTaskUseCase getTask;

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Project saved = createProject.create(request.toDomain(principal.getId()));
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ProjectResponse.from(saved));
    }

    @GetMapping
    public List<ProjectResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return getProject.findByUserId(principal.getId()).stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
    public ProjectResponse get(@PathVariable("projectId") @Positive Long projectId) {
        return ProjectResponse.from(getProject.getById(projectId));
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
    public ProjectResponse update(@PathVariable("projectId") @Positive Long projectId,
            @Valid @RequestBody UpdateProjectRequest request) {
        return ProjectResponse.from(updateProject.update(projectId, request.title(), request.description()));
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
    public ResponseEntity<Void> delete(@PathVariable("projectId") @Positive Long projectId) {
        deleteProject.delete(projectId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/tasks")
    @PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
    public List<TaskResponse> tasks(@PathVariable("projectId") @Positive Long projectId) {
        return getTask.findByProjectId(projectId).stream().map(TaskResponse::from).toList();
    }
}
