package com.koyof.KoyoTask.infrastructure.adapter.in.rest.controller;
import com.koyof.KoyoTask.application.port.in.*;
import com.koyof.KoyoTask.domain.model.ProjectColumn;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.workspace.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;

@RestController
@RequestMapping("/v1/projects/{projectId}/columns")
@RequiredArgsConstructor
@PreAuthorize("@resourceAuthorization.ownsProject(#projectId, authentication)")
public class ProjectColumnController {
    private final CreateProjectColumnUseCase createColumn;
    private final GetProjectColumnUseCase getColumn;
    private final UpdateProjectColumnUseCase updateColumn;
    private final MoveProjectColumnUseCase moveColumn;
    private final DeleteProjectColumnUseCase deleteColumn;

    @PostMapping
    public ResponseEntity<ProjectColumnResponse> create(@PathVariable("projectId") @Positive Long projectId,
            @Valid @RequestBody ProjectColumnRequest request) {
        ProjectColumn saved = createColumn.create(request.toDomain(projectId));
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ProjectColumnResponse.from(saved));
    }

    @GetMapping
    public List<ProjectColumnResponse> list(@PathVariable("projectId") @Positive Long projectId) {
        return getColumn.findByProjectId(projectId).stream().map(ProjectColumnResponse::from).toList();
    }

    @GetMapping("/{columnId}")
    public ProjectColumnResponse get(@PathVariable("projectId") @Positive Long projectId,
            @PathVariable("columnId") @Positive Long columnId) {
        return ProjectColumnResponse.from(getColumn.getById(projectId, columnId));
    }

    @PutMapping("/{columnId}")
    public ProjectColumnResponse update(@PathVariable("projectId") @Positive Long projectId,
            @PathVariable("columnId") @Positive Long columnId, @Valid @RequestBody ProjectColumnRequest request) {
        return ProjectColumnResponse.from(updateColumn.update(projectId, columnId, request.name(), request.color()));
    }

    @PatchMapping("/{columnId}/position")
    public ProjectColumnResponse move(@PathVariable("projectId") @Positive Long projectId,
            @PathVariable("columnId") @Positive Long columnId, @Valid @RequestBody MoveProjectColumnRequest request) {
        return ProjectColumnResponse.from(moveColumn.move(projectId, columnId, request.positionOrder()));
    }

    @DeleteMapping("/{columnId}")
    public ResponseEntity<Void> delete(@PathVariable("projectId") @Positive Long projectId,
            @PathVariable("columnId") @Positive Long columnId) {
        deleteColumn.delete(projectId, columnId);
        return ResponseEntity.noContent().build();
    }
}
