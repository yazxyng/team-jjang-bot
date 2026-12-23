package com.teamjjang.risk;

import com.teamjjang.member.Member;
import com.teamjjang.plan.PlanState;
import com.teamjjang.progress.TaskProgress;
import com.teamjjang.task.Task;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * 작업 기록만으로 계산한 팀 신호(0 낮음, 1 보통, 2 높음)와 해당하는 팀원 수.
 * 사람을 평가한 값이 아니라 먼저 이야기해 볼 만한 상황을 알려 주는 용도다.
 */
public record TeamSignals(int overload, int overloadedMembers, int inactivity, int inactiveMembers, int isolation, int isolatedMembers) {
    private static final int QUIET_DAYS = 3, LONG_QUIET_DAYS = 5;

    /** planStart는 첫 계산 시각. 그 전부터 멈춰 있었다고 보지 않는다. */
    public static TeamSignals evaluate(PlanState state, Instant planStart, Instant now) {
        int busy = 0, overloaded = 0, quiet = 0, longQuiet = 0, isolated = 0;
        for (Member member : state.members()) {
            List<Task> own = state.activeTasks().stream().filter(task -> member.getId().equals(task.getAssigneeId())).toList();
            List<Task> remaining = own.stream().filter(task -> !state.done(task)).toList();
            if (!remaining.isEmpty()) {
                double need = state.loadDays(member) / Math.max(1, state.availableDays());
                if (need > 1) overloaded++;
                else if (need > 0.7) busy++;
            }
            List<Task> ready = remaining.stream().filter(state::ready).toList();
            if (!ready.isEmpty()) {
                long days = quietDays(state, own, ready, planStart, now);
                if (days >= LONG_QUIET_DAYS) longQuiet++;
                else if (days >= QUIET_DAYS) quiet++;
            }
            boolean stuck = !remaining.isEmpty() && ready.isEmpty() && remaining.stream()
                    .flatMap(task -> state.predecessors(task.getId()).stream())
                    .map(id -> state.tasks().stream().filter(task -> task.getId().equals(id)).findFirst().orElseThrow())
                    .anyMatch(task -> state.ready(task) && !member.getId().equals(task.getAssigneeId())
                            && quietDays(state, List.of(task), List.of(task), planStart, now) >= QUIET_DAYS);
            if (stuck || own.isEmpty() && !state.remainingTasks().isEmpty()) isolated++;
        }
        return new TeamSignals(overloaded > 0 ? 2 : busy > 0 ? 1 : 0, overloaded + busy,
                longQuiet > 0 ? 2 : quiet > 0 ? 1 : 0, longQuiet + quiet, Math.min(2, isolated), isolated);
    }

    /** 시작할 수 있게 된 뒤로, 또는 마지막 기록 뒤로 지난 날 수. */
    private static long quietDays(PlanState state, List<Task> own, List<Task> ready, Instant planStart, Instant now) {
        Instant since = ready.stream().map(task -> readySince(state, task, planStart)).min(Comparator.naturalOrder()).orElse(now);
        for (Task task : own) {
            TaskProgress latest = state.latestProgress().get(task.getId());
            if (latest != null && latest.getRecordedAt().isAfter(since)) since = latest.getRecordedAt();
        }
        return Duration.between(since, now).toDays();
    }
    private static Instant readySince(PlanState state, Task task, Instant planStart) {
        Instant since = planStart;
        if (task.getAssignedAt() != null && task.getAssignedAt().isAfter(since)) since = task.getAssignedAt();
        for (long predecessor : state.predecessors(task.getId())) {
            TaskProgress finished = state.latestProgress().get(predecessor);
            if (finished != null && finished.getRecordedAt().isAfter(since)) since = finished.getRecordedAt();
        }
        return since;
    }
    int[] levels() { return new int[] {overload, inactivity, isolation}; }
}
