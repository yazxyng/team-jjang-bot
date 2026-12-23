package com.teamjjang.plan;

import com.teamjjang.member.Member;
import com.teamjjang.progress.TaskProgress;
import com.teamjjang.project.Project;
import com.teamjjang.simulation.*;
import com.teamjjang.task.Task;
import com.teamjjang.task.TaskDependency;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/** 한 시점의 프로젝트 계획 전체. 저장된 데이터를 계산기의 입력으로 바꾼다. */
public record PlanState(Project project, List<Member> members, List<Task> tasks, Map<Long, TaskProgress> latestProgress,
                        List<Dependency> dependencies, LocalDate today) {
    public static final int ITERATIONS = 5_000;
    public static final long SEED = 20_261_020L;
    private static final long UNASSIGNED = 0;

    public static Dependency toEdge(TaskDependency dependency) {
        return new Dependency(dependency.getPredecessorId(), dependency.getSuccessorId(), dependency.isOverlapAllowed());
    }

    public int percent(Task task) {
        TaskProgress latest = latestProgress.get(task.getId());
        return latest == null ? 0 : latest.getPercent();
    }
    public boolean done(Task task) { return percent(task) == 100; }
    public List<Task> activeTasks() { return tasks.stream().filter(task -> !task.isExcluded()).toList(); }
    public List<Task> remainingTasks() { return activeTasks().stream().filter(task -> !done(task)).toList(); }
    public Member member(Long id) {
        return members.stream().filter(member -> member.getId().equals(id)).findFirst().orElse(null);
    }
    /** 오늘과 마감일을 모두 포함한 날 수. 마감이 지났으면 0. */
    public long availableDays() { return Math.max(0, ChronoUnit.DAYS.between(today, project.getDeadline()) + 1); }

    /** 직접 적은 남은 시간이 있으면 그 값을, 없으면 "예상 시간 × 남은 비율"을 쓴다. */
    public Job job(Task task) {
        long worker = task.getAssigneeId() == null ? UNASSIGNED : task.getAssigneeId();
        if (done(task)) return new Job(task.getId(), worker, 0, 0, 0);
        TaskProgress latest = latestProgress.get(task.getId());
        double ratio = latest != null && latest.getRemainingHours() != null
                ? (double) latest.getRemainingHours() / task.getLikelyHours()
                : (100 - percent(task)) / 100.0;
        return new Job(task.getId(), worker, task.getOptimisticHours() * ratio, task.getLikelyHours() * ratio, task.getPessimisticHours() * ratio);
    }
    public double remainingHours(Task task) { return job(task).mean(); }

    /** 팀원이 남은 작업을 끝내는 데 필요한 날 수. */
    public double loadDays(Member member) {
        return remainingTasks().stream().filter(task -> member.getId().equals(task.getAssigneeId()))
                .mapToDouble(this::remainingHours).sum() / member.getDailyHours();
    }

    /** 제외한 작업을 건너뛰고 실제로 기다려야 하는 선행 작업. */
    public Set<Long> predecessors(long taskId) {
        return bypass(dependencies, excludedIds()).stream().filter(edge -> edge.successor() == taskId)
                .map(Dependency::predecessor).collect(Collectors.toCollection(TreeSet::new));
    }
    public boolean ready(Task task) {
        if (task.isExcluded() || done(task)) return false;
        Set<Long> waiting = remainingTasks().stream().map(Task::getId).collect(Collectors.toSet());
        return predecessors(task.getId()).stream().noneMatch(waiting::contains);
    }

    public ScheduleSimulator.Result simulate(Scenario scenario) {
        Set<Long> excluded = excludedIds();
        excluded.addAll(scenario.excluded());
        List<Job> jobs = new ArrayList<>();
        for (Task task : tasks) {
            if (excluded.contains(task.getId())) continue;
            Job job = job(task);
            if (scenario.finished().contains(job.id())) job = new Job(job.id(), job.workerId(), 0, 0, 0);
            Long worker = scenario.reassigned().get(job.id());
            if (worker != null) job = new Job(job.id(), worker, job.optimistic(), job.likely(), job.pessimistic());
            jobs.add(job);
        }
        List<Dependency> edges = scenario.parallel() == null ? dependencies
                : Dependency.runInParallel(dependencies, scenario.parallel()[0], scenario.parallel()[1]);
        Map<Long, Integer> dailyHours = new HashMap<>();
        members.forEach(member -> dailyHours.put(member.getId(), member.getDailyHours()));
        // 담당자가 없는 작업은 시간이 가장 적은 팀원 한 명이 차례로 맡는다고 가정한다.
        dailyHours.put(UNASSIGNED, members.stream().mapToInt(Member::getDailyHours).min().orElse(Member.DEFAULT_DAILY_HOURS));
        return ScheduleSimulator.run(new ScheduleSimulator.Input(jobs, bypass(edges, excluded), dailyHours, availableDays(), ITERATIONS, SEED));
    }

    /** 0~100 정수. 추정치이므로 남은 작업이 있으면 100%라고 말하지 않는다. */
    public static int percentOf(ScheduleSimulator.Result result) {
        int rounded = (int) Math.round(result.probability() * 100);
        return result.meanFinish() > 0 ? Math.min(99, rounded) : 100;
    }

    private Set<Long> excludedIds() {
        return tasks.stream().filter(Task::isExcluded).map(Task::getId).collect(Collectors.toCollection(HashSet::new));
    }
    private static List<Dependency> bypass(List<Dependency> edges, Set<Long> excluded) {
        List<Dependency> result = edges;
        for (long id : excluded) {
            Map<List<Long>, Dependency> next = new LinkedHashMap<>();
            for (Dependency edge : result) {
                if (edge.predecessor() != id && edge.successor() != id) next.put(List.of(edge.predecessor(), edge.successor()), edge);
            }
            for (Dependency in : result) {
                if (in.successor() != id) continue;
                for (Dependency out : result) {
                    if (out.predecessor() == id) {
                        next.putIfAbsent(List.of(in.predecessor(), out.successor()), new Dependency(in.predecessor(), out.successor(), false));
                    }
                }
            }
            result = List.copyOf(next.values());
        }
        return result;
    }
}
