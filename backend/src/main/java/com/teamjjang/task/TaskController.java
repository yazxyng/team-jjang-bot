package com.teamjjang.task;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService service;
    private final TaskDependencyService dependencies;
    public TaskController(TaskService service, TaskDependencyService dependencies) {
        this.service = service; this.dependencies = dependencies;
    }
    @GetMapping
    public List<TaskDtos.View> list(@PathVariable Long projectId, @RequestParam(required = false) Long assigneeId,
                                    @RequestParam(defaultValue = "false") boolean unassigned) {
        return service.list(projectId, assigneeId, unassigned);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TaskDtos.View create(@PathVariable Long projectId, @Valid @RequestBody TaskDtos.Create input) {
        return service.create(projectId, input);
    }
    @PatchMapping("/{taskId}/assignee")
    public TaskDtos.View changeAssignee(@PathVariable Long projectId, @PathVariable Long taskId, @Valid @RequestBody TaskDtos.ChangeAssignee input) {
        return service.changeAssignee(projectId, taskId, input);
    }
    @PatchMapping("/{taskId}")
    public TaskDtos.View update(@PathVariable Long projectId, @PathVariable Long taskId, @Valid @RequestBody TaskDtos.Update input) {
        return service.update(projectId, taskId, input);
    }
    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long projectId, @PathVariable Long taskId) {
        service.delete(projectId, taskId);
    }
    @PatchMapping("/{taskId}/excluded")
    public TaskDtos.View changeExcluded(@PathVariable Long projectId, @PathVariable Long taskId, @Valid @RequestBody TaskDtos.ChangeExcluded input) {
        return service.changeExcluded(projectId, taskId, input);
    }
    @GetMapping("/{taskId}/dependencies")
    public List<TaskDtos.DependencyView> dependencies(@PathVariable Long projectId, @PathVariable Long taskId) {
        return dependencies.list(projectId, taskId);
    }
    @PostMapping("/{taskId}/dependencies")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDtos.DependencyView addDependency(@PathVariable Long projectId, @PathVariable Long taskId, @Valid @RequestBody TaskDtos.AddDependency input) {
        return dependencies.create(projectId, taskId, input);
    }
    @DeleteMapping("/{taskId}/dependencies/{predecessorTaskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDependency(@PathVariable Long projectId, @PathVariable Long taskId, @PathVariable Long predecessorTaskId) {
        dependencies.delete(projectId, taskId, predecessorTaskId);
    }

}
