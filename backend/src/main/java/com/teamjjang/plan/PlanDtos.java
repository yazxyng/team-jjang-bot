package com.teamjjang.plan;

import com.teamjjang.member.MemberDtos;
import com.teamjjang.member.MemberDtos.Create;
import com.teamjjang.project.ProjectDtos;
import com.teamjjang.project.ProjectType;
import com.teamjjang.risk.RiskLevel;
import com.teamjjang.task.TaskPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public final class PlanDtos {
    private PlanDtos() {}
    public record Setup(@NotBlank @Size(max = 100) String name, @NotNull @Size(max = 2000) String description,
                        @NotNull @FutureOrPresent LocalDate deadline, @NotNull ProjectType type,
                        @NotNull @Size(min = 1, max = 20) List<@NotNull @Valid Create> members) {}
    public enum TaskStatus { DONE, IN_PROGRESS, READY, WAITING, EXCLUDED }
    public record TaskItem(Long id, String title, String category, TaskPriority priority, Long assigneeId, boolean roleMatched,
                           int optimisticHours, int likelyHours, int pessimisticHours, int percent, double remainingHours,
                           TaskStatus status, Set<Long> predecessorIds, LocalDate startDate, LocalDate endDate, Instant lastRecordedAt) {}
    /** expectedFinish는 절반의 시행이, cautiousFinish는 80%의 시행이 끝난 날짜. */
    public record Forecast(int probability, Integer previousProbability, RiskLevel level, LocalDate expectedFinish,
                           LocalDate cautiousFinish, long availableDays, int remainingTasks, long unassignedTasks, int iterations) {}
    /** 작업이 하나도 없으면 forecast는 null이다. */
    public record Overview(ProjectDtos.View project, List<MemberDtos.View> members, List<TaskItem> tasks, Forecast forecast) {}
    /** share는 지금 시작할 수 있는 작업들의 일정 단축 효과 중 이 작업의 비율(%). */
    public record TodayTask(Long id, String title, Long assigneeId, int percent, double remainingHours, int share, double daysSaved) {}
}
