package com.teamjjang.plan;

import com.teamjjang.common.ApiException;
import com.teamjjang.member.*;
import com.teamjjang.project.*;
import com.teamjjang.risk.*;
import com.teamjjang.simulation.ScheduleSimulator;
import com.teamjjang.task.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PlanService {
    /** 선호 역할이 아닌 작업을 맡을 때의 불리함. 한 사람에게 몰리면 이 값보다 작업량 차이가 우선한다. */
    private static final double ROLE_MISMATCH_COST = 1.5;
    private final ProjectRepository projects;
    private final ProjectService projectService;
    private final MemberRepository members;
    private final TaskRepository tasks;
    private final TaskDependencyRepository dependencies;
    private final PlanReader reader;
    private final RiskService risk;
    public PlanService(ProjectRepository projects, ProjectService projectService, MemberRepository members, TaskRepository tasks,
                       TaskDependencyRepository dependencies, PlanReader reader, RiskService risk) {
        this.projects = projects; this.projectService = projectService; this.members = members; this.tasks = tasks;
        this.dependencies = dependencies; this.reader = reader; this.risk = risk;
    }

    /** 프로젝트·팀원·기본 작업·배정을 한 트랜잭션으로 만들어, 실패하면 아무것도 남지 않게 한다. */
    @Transactional
    public ProjectDtos.View setup(PlanDtos.Setup input) {
        Project project = projects.save(new Project(input.name().trim(), input.description().trim(), input.deadline(), input.type()));
        for (MemberDtos.Create member : input.members()) {
            members.save(new Member(project, member.name().trim(), member.role().trim(), member.confidence(), member.dailyHours()));
        }
        fill(project);
        return ProjectDtos.View.from(project);
    }

    /** 작업이 없으면 기본 작업을 만들고, 담당자가 없는 작업만 배정한다. 이미 정한 담당자는 바꾸지 않는다. */
    @Transactional
    public PlanDtos.Overview generate(Long projectId) {
        Project project = projectService.lock(projectId);
        if (members.findByProject_IdOrderByIdAsc(projectId).isEmpty()) {
            throw ApiException.badRequest("역할을 배정하려면 팀원을 먼저 등록해 주세요.");
        }
        fill(project);
        return overview(projectId);
    }

    private void fill(Project project) {
        PlanState state = reader.read(project.getId());
        boolean created = state.tasks().isEmpty();
        if (created) {
            createTasks(project);
            state = reader.read(project.getId());
        }
        assign(state);
        risk.record(project.getId(), created ? "첫 계획 생성" : "역할 자동 배정");
    }

    private void createTasks(Project project) {
        List<Task> created = new ArrayList<>();
        for (PlanTemplates.Item item : PlanTemplates.of(project.getType())) {
            Task task = tasks.save(new Task(project, null, item.title(), item.optimistic(), item.likely(), item.pessimistic(),
                    item.category(), item.priority()));
            item.after().forEach(index -> dependencies.save(new TaskDependency(task, created.get(index), false)));
            item.overlap().forEach(index -> dependencies.save(new TaskDependency(task, created.get(index), true)));
            created.add(task);
        }
    }

    /** 큰 작업부터, 맡았을 때 끝나는 시점이 가장 이른 팀원에게 준다. 선호 역할과 자신감은 가중치로 반영한다. */
    private void assign(PlanState state) {
        Map<Long, Double> load = new HashMap<>();
        state.members().forEach(member -> load.put(member.getId(), state.loadDays(member)));
        state.remainingTasks().stream().filter(task -> task.getAssigneeId() == null)
                .sorted(Comparator.<Task>comparingDouble(task -> -state.remainingHours(task)).thenComparing(Task::getId))
                .forEach(task -> {
                    double hours = state.remainingHours(task);
                    Member best = state.members().stream().min(Comparator.<Member>comparingDouble(member -> {
                        double weight = RoleMatcher.matches(member.getRole(), task.getCategory())
                                ? 1 - 0.05 * (member.getConfidence() - Member.DEFAULT_CONFIDENCE) : ROLE_MISMATCH_COST;
                        return (load.get(member.getId()) + hours / member.getDailyHours()) * weight;
                    }).thenComparing(Member::getId)).orElseThrow();
                    task.changeAssignee(best);
                    load.merge(best.getId(), hours / best.getDailyHours(), Double::sum);
                });
    }

    public PlanDtos.Overview overview(Long projectId) {
        PlanState state = reader.read(projectId);
        ScheduleSimulator.Result result = state.simulate(Scenario.CURRENT);
        List<PlanDtos.TaskItem> items = state.tasks().stream().map(task -> item(state, result, task)).toList();
        PlanDtos.Forecast forecast = null;
        if (!state.activeTasks().isEmpty()) {
            int probability = PlanState.percentOf(result);
            var remaining = state.remainingTasks();
            forecast = new PlanDtos.Forecast(probability, risk.previousProbability(projectId, probability), RiskLevel.of(probability),
                    remaining.isEmpty() ? null : lastDay(state.today(), result.p50Finish()),
                    remaining.isEmpty() ? null : lastDay(state.today(), result.p80Finish()),
                    state.availableDays(), remaining.size(),
                    remaining.stream().filter(task -> task.getAssigneeId() == null).count(), PlanState.ITERATIONS);
        }
        return new PlanDtos.Overview(ProjectDtos.View.from(state.project()),
                state.members().stream().map(MemberDtos.View::from).toList(), items, forecast);
    }

    private PlanDtos.TaskItem item(PlanState state, ScheduleSimulator.Result result, Task task) {
        PlanDtos.TaskStatus status = task.isExcluded() ? PlanDtos.TaskStatus.EXCLUDED
                : state.done(task) ? PlanDtos.TaskStatus.DONE
                : state.percent(task) > 0 ? PlanDtos.TaskStatus.IN_PROGRESS
                : state.ready(task) ? PlanDtos.TaskStatus.READY : PlanDtos.TaskStatus.WAITING;
        boolean scheduled = !task.isExcluded() && !state.done(task);
        var window = result.windows().get(task.getId());
        var latest = state.latestProgress().get(task.getId());
        Member assignee = state.member(task.getAssigneeId());
        Set<Long> direct = new TreeSet<>();
        state.dependencies().stream().filter(edge -> edge.successor() == task.getId()).forEach(edge -> direct.add(edge.predecessor()));
        return new PlanDtos.TaskItem(task.getId(), task.getTitle(), task.getCategory(), task.getPriority(), task.getAssigneeId(),
                assignee != null && RoleMatcher.matches(assignee.getRole(), task.getCategory()),
                task.getOptimisticHours(), task.getLikelyHours(), task.getPessimisticHours(), state.percent(task),
                oneDecimal(state.remainingHours(task)), status, direct,
                scheduled ? state.today().plusDays((long) window.start()) : null,
                scheduled ? lastDay(state.today(), window.end()) : null,
                latest == null ? null : latest.getRecordedAt());
    }

    /** 지금 시작할 수 있는 작업을, 끝냈을 때 프로젝트 종료가 많이 당겨지는 순서로 돌려준다. */
    public List<PlanDtos.TodayTask> today(Long projectId) {
        PlanState state = reader.read(projectId);
        double base = state.simulate(Scenario.CURRENT).meanFinish();
        Map<Task, Double> saved = new LinkedHashMap<>();
        for (Task task : state.remainingTasks()) {
            if (state.ready(task)) saved.put(task, Math.max(0, base - state.simulate(Scenario.finish(task.getId())).meanFinish()));
        }
        double total = saved.values().stream().mapToDouble(Double::doubleValue).sum();
        return saved.entrySet().stream()
                .sorted(Map.Entry.<Task, Double>comparingByValue().reversed().thenComparing(entry -> entry.getKey().getId()))
                .map(entry -> new PlanDtos.TodayTask(entry.getKey().getId(), entry.getKey().getTitle(), entry.getKey().getAssigneeId(),
                        state.percent(entry.getKey()), oneDecimal(state.remainingHours(entry.getKey())),
                        total == 0 ? 0 : (int) Math.round(entry.getValue() / total * 100), oneDecimal(entry.getValue())))
                .toList();
    }

    /** 걸린 날 수의 마지막 날. 하루 안에 끝나면 오늘이다. */
    private static LocalDate lastDay(LocalDate today, double days) {
        return today.plusDays(Math.max(0, (long) Math.ceil(days) - 1));
    }
    private static double oneDecimal(double value) { return Math.round(value * 10) / 10.0; }
}
