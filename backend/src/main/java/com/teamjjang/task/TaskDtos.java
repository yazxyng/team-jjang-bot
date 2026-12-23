package com.teamjjang.task;

import jakarta.validation.constraints.*;

public final class TaskDtos {
    private TaskDtos() {}
    public record Create(@NotBlank @Size(max = 200) String title, @Positive Long assigneeId, @NotNull @Min(1) @Max(100000) Integer optimisticHours, @NotNull @Min(1) @Max(100000) Integer likelyHours, @NotNull @Min(1) @Max(100000) Integer pessimisticHours, @Size(max = 50) String category, TaskPriority priority) {}
    public record View(Long id, Long projectId, Long assigneeId, String title, int optimisticHours, int likelyHours, int pessimisticHours, String category, TaskPriority priority, boolean excluded) {
        public static View from(Task task) {
            return new View(task.getId(), task.getProjectId(), task.getAssigneeId(), task.getTitle(),
                    task.getOptimisticHours(), task.getLikelyHours(), task.getPessimisticHours(),
                    task.getCategory(), task.getPriority(), task.isExcluded());
        }
    }
    public record AddDependency(@NotNull @Positive Long predecessorTaskId, Boolean overlapAllowed) {}
    public record DependencyView(Long id, Long taskId, Long predecessorTaskId, String predecessorTitle, boolean overlapAllowed) {
        public static DependencyView from(TaskDependency dependency) {
            return new DependencyView(dependency.getId(), dependency.getSuccessorId(), dependency.getPredecessorId(),
                    dependency.getPredecessor().getTitle(), dependency.isOverlapAllowed());
        }
    }
    public record ChangeExcluded(@NotNull Boolean excluded) {}
    public record ChangeAssignee(@Positive Long assigneeId){}
    public record Update(@NotBlank @Size(max=200) String title, @NotNull @Min(1) @Max(100000) Integer optimisticHours,@NotNull @Min(1) @Max(100000) Integer likelyHours, @NotNull @Min(1) @Max(100000) Integer pessimisticHours){}
}
