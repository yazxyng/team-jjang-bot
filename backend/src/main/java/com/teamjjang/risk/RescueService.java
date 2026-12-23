package com.teamjjang.risk;

import com.teamjjang.common.ApiException;
import com.teamjjang.member.Member;
import com.teamjjang.plan.*;
import com.teamjjang.project.ProjectService;
import com.teamjjang.risk.RiskDtos.*;
import com.teamjjang.simulation.Dependency;
import com.teamjjang.simulation.ScheduleSimulator;
import com.teamjjang.task.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 가능한 계획 변경을 하나씩 다시 시뮬레이션해, 효과가 있는 것만 제안한다. */
@Service
@Transactional(readOnly = true)
public class RescueService {
    private static final int MAX_OPTIONS = 3, MAX_TASKS = 8, MAX_MEMBERS = 3;
    private static final double MIN_DAYS_SAVED = 0.5;
    private final PlanReader reader;
    private final RiskService risk;
    private final ProjectService projects;
    private final TaskRepository tasks;
    private final TaskDependencyRepository dependencies;
    public RescueService(PlanReader reader, RiskService risk, ProjectService projects, TaskRepository tasks, TaskDependencyRepository dependencies) {
        this.reader = reader; this.risk = risk; this.projects = projects; this.tasks = tasks; this.dependencies = dependencies;
    }

    private record Candidate(Option option, Scenario scenario, long taskId, String reason) {}

    public Rescue find(Long projectId) {
        PlanState state = reader.read(projectId);
        if (state.activeTasks().isEmpty()) throw ApiException.badRequest("작업을 먼저 등록해 주세요.");
        int probability = PlanState.percentOf(state.simulate(Scenario.CURRENT));
        return new Rescue(probability, risk.previousProbability(projectId, probability), RiskLevel.of(probability),
                candidates(state).stream().map(Candidate::option).toList());
    }

    @Transactional
    public Applied apply(Long projectId, String optionId) {
        projects.lock(projectId);
        PlanState state = reader.read(projectId);
        // 화면을 연 뒤 계획이 바뀌었을 수 있으므로 지금도 유효한 제안인지 다시 계산한다.
        Candidate chosen = candidates(state).stream().filter(candidate -> candidate.option().id().equals(optionId)).findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "그사이 계획이 바뀌었어요. 새로 계산한 방법을 확인해 주세요."));
        int before = PlanState.percentOf(state.simulate(Scenario.CURRENT));
        Scenario scenario = chosen.scenario();
        for (Task task : state.tasks()) {
            if (scenario.excluded().contains(task.getId())) task.changeExcluded(true);
            Long assignee = scenario.reassigned().get(task.getId());
            if (assignee != null) task.changeAssignee(state.member(assignee));
        }
        if (scenario.parallel() != null) runInParallel(projectId, state, scenario.parallel()[0], scenario.parallel()[1]);
        risk.record(projectId, chosen.reason());
        return new Applied(before, chosen.option().probability(), chosen.reason());
    }

    private void runInParallel(Long projectId, PlanState state, long a, long b) {
        List<Dependency> next = Dependency.runInParallel(state.dependencies(), a, b);
        for (TaskDependency stored : dependencies.findByProject(projectId)) {
            if (!next.contains(PlanState.toEdge(stored))) dependencies.delete(stored);
        }
        for (Dependency edge : next) {
            if (!state.dependencies().contains(edge)) {
                dependencies.save(new TaskDependency(tasks.getReferenceById(edge.successor()), tasks.getReferenceById(edge.predecessor()), edge.overlapAllowed()));
            }
        }
    }

    private List<Candidate> candidates(PlanState state) {
        List<Task> remaining = state.remainingTasks();
        if (remaining.isEmpty()) return List.of();
        ScheduleSimulator.Result base = state.simulate(Scenario.CURRENT);
        List<Candidate> found = new ArrayList<>();

        remaining.stream().filter(task -> task.getPriority() == TaskPriority.COULD).limit(MAX_TASKS).forEach(task ->
                add(found, state, base, "EXCLUDE:" + task.getId(), OptionType.EXCLUDE, task.getTitle() + " 제외",
                        "COULD 항목", Scenario.exclude(task.getId()), task.getId(), "작업 제외: " + task.getTitle()));

        List<Member> lightest = state.members().stream().sorted(Comparator.comparingDouble(state::loadDays)).limit(MAX_MEMBERS).toList();
        remaining.stream().sorted(Comparator.comparingDouble(task -> -state.remainingHours(task))).limit(MAX_TASKS).forEach(task -> {
            Member current = state.member(task.getAssigneeId());
            for (Member member : lightest) {
                if (current != null && member.getId().equals(current.getId())) continue;
                String change = (current == null ? "미배정" : current.getName()) + " → " + member.getName();
                String match = RoleMatcher.matches(member.getRole(), task.getCategory()) ? " · 선호 역할" : "";
                add(found, state, base, "REASSIGN:" + task.getId() + ":" + member.getId(), OptionType.REASSIGN, task.getTitle() + " 담당 변경",
                        change + to(member.getName()) + " 재배정" + match, Scenario.reassign(task.getId(), member.getId()), task.getId(),
                        "담당 변경: " + task.getTitle() + " (" + change + ")");
            }
        });

        Map<Long, Task> active = new HashMap<>();
        remaining.forEach(task -> active.put(task.getId(), task));
        for (Dependency edge : state.dependencies()) {
            Task first = active.get(edge.predecessor()), second = active.get(edge.successor());
            if (!edge.overlapAllowed() || first == null || second == null) continue;
            String id = "PARALLEL:" + first.getId() + ":" + second.getId();
            String pair = first.getTitle() + "·" + second.getTitle();
            if (first.getAssigneeId() == null || !first.getAssigneeId().equals(second.getAssigneeId())) {
                add(found, state, base, id, OptionType.PARALLEL, pair + " 병렬 진행", "동시 진행 가능 확인됨",
                        Scenario.parallel(first.getId(), second.getId()), second.getId(), "병렬 진행: " + pair);
                continue;
            }
            for (Member member : lightest) {
                if (member.getId().equals(first.getAssigneeId())) continue;
                add(found, state, base, id + ":" + member.getId(), OptionType.PARALLEL, pair + " 병렬 진행",
                        second.getTitle() + " 담당을 " + member.getName() + to(member.getName()) + " 변경",
                        Scenario.parallel(first.getId(), second.getId(), member.getId()), second.getId(),
                        "병렬 진행: " + pair + " (" + second.getTitle() + " → " + member.getName() + ")");
            }
        }
        return pick(found);
    }

    private static void add(List<Candidate> found, PlanState state, ScheduleSimulator.Result base, String id, OptionType type,
                            String title, String description, Scenario scenario, long taskId, String reason) {
        ScheduleSimulator.Result result = state.simulate(scenario);
        int before = PlanState.percentOf(base), after = PlanState.percentOf(result);
        double saved = Math.round((base.meanFinish() - result.meanFinish()) * 10) / 10.0;
        if (after < before || after == before && saved < MIN_DAYS_SAVED) return;
        found.add(new Candidate(new Option(id, type, title, description, after, after - before, saved), scenario, taskId, reason));
    }

    /** 이름 뒤에 붙는 조사. 받침이 있으면(ㄹ 제외) "으로", 없으면 "로". */
    static String to(String name) {
        char last = name.charAt(name.length() - 1);
        int coda = last >= '가' && last <= '힣' ? (last - '가') % 28 : 0;
        return coda == 0 || coda == 8 ? "로" : "으로";
    }

    /** 종류마다 가장 좋은 것을 하나씩 고르고, 자리가 남으면 다음으로 좋은 것을 채운다. */
    private static List<Candidate> pick(List<Candidate> found) {
        Comparator<Candidate> best = Comparator.<Candidate>comparingInt(candidate -> -candidate.option().probability())
                .thenComparingDouble(candidate -> -candidate.option().daysSaved()).thenComparing(candidate -> candidate.option().id());
        found.sort(best);
        List<Candidate> picked = new ArrayList<>();
        Set<OptionType> types = EnumSet.noneOf(OptionType.class);
        for (Candidate candidate : found) if (types.add(candidate.option().type())) picked.add(candidate);
        for (Candidate candidate : found) {
            if (picked.size() >= MAX_OPTIONS) break;
            boolean sameTask = picked.stream().anyMatch(other -> other.option().type() == candidate.option().type() && other.taskId() == candidate.taskId());
            if (!sameTask) picked.add(candidate);
        }
        picked.sort(best);
        return picked;
    }
}
