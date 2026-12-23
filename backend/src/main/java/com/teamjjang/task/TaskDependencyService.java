package com.teamjjang.task;

import com.teamjjang.common.ApiException;
import com.teamjjang.project.ProjectService;
import com.teamjjang.risk.RiskService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskDependencyService {
    private final TaskDependencyRepository dependencies;
    private final TaskService tasks;
    private final ProjectService projects;
    private final RiskService risk;
    public TaskDependencyService(TaskDependencyRepository dependencies, TaskService tasks, ProjectService projects, RiskService risk) {
        this.dependencies = dependencies; this.tasks = tasks; this.projects = projects; this.risk = risk;
    }
    public List<TaskDtos.DependencyView> list(Long projectId, Long taskId) {
        tasks.require(projectId, taskId);
        return dependencies.findPredecessors(taskId).stream().map(TaskDtos.DependencyView::from).toList();
    }
    @Transactional
    public TaskDtos.DependencyView create(Long projectId, Long taskId, TaskDtos.AddDependency input) {
        // 동시에 등록된 두 연결이 함께 순환을 만들지 않도록 프로젝트 단위로 잠근다.
        projects.lock(projectId);
        Task successor = tasks.require(projectId, taskId);
        if (taskId.equals(input.predecessorTaskId())) {
            throw ApiException.badRequest("자기 자신을 선행 작업으로 지정할 수 없습니다.");
        }
        Task predecessor = tasks.require(projectId, input.predecessorTaskId());
        if (dependencies.findBySuccessor_IdAndPredecessor_Id(taskId, predecessor.getId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 연결된 선행 작업입니다.");
        }
        if (dependsOn(projectId, predecessor.getId(), taskId)) {
            throw new ApiException(HttpStatus.CONFLICT, "작업 순서가 순환하는 연결은 만들 수 없습니다.");
        }
        var saved = dependencies.save(new TaskDependency(successor, predecessor, Boolean.TRUE.equals(input.overlapAllowed())));
        risk.record(projectId, "작업 순서 변경");
        return TaskDtos.DependencyView.from(saved);
    }
    @Transactional
    public void delete(Long projectId, Long taskId, Long predecessorId) {
        projects.lock(projectId);
        tasks.require(projectId, taskId);
        tasks.require(projectId, predecessorId);
        dependencies.delete(dependencies.findBySuccessor_IdAndPredecessor_Id(taskId, predecessorId)
                .orElseThrow(() -> ApiException.notFound("작업 연결")));
        risk.record(projectId, "작업 순서 변경");
    }
    /** start에서 선행 작업을 거슬러 올라가 target에 닿는지 확인한다. */
    private boolean dependsOn(Long projectId, Long start, Long target) {
        Map<Long, List<Long>> predecessors = new HashMap<>();
        for (TaskDependency edge : dependencies.findByProject(projectId)) {
            predecessors.computeIfAbsent(edge.getSuccessorId(), key -> new ArrayList<>()).add(edge.getPredecessorId());
        }
        Deque<Long> queue = new ArrayDeque<>(List.of(start));
        Set<Long> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            Long current = queue.pop();
            if (current.equals(target)) return true;
            if (visited.add(current)) queue.addAll(predecessors.getOrDefault(current, List.of()));
        }
        return false;
    }
}
