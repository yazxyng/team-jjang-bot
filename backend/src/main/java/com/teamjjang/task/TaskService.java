package com.teamjjang.task;

import com.teamjjang.common.ApiException;
import com.teamjjang.member.Member;
import com.teamjjang.member.MemberRepository;
import com.teamjjang.progress.TaskProgress;
import com.teamjjang.progress.TaskProgressRepository;
import com.teamjjang.project.ProjectService;
import com.teamjjang.risk.RiskService;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository tasks;
    private final MemberRepository members;
    private final ProjectService projects;
    private final TaskProgressRepository progress;
    private final TaskDependencyRepository dependencies;
    private final RiskService risk;
    public TaskService(TaskRepository tasks, MemberRepository members, ProjectService projects, TaskProgressRepository progress,
                       TaskDependencyRepository dependencies, RiskService risk) {
        this.dependencies=dependencies;
        this.risk=risk;
        this.tasks=tasks;
        this.members=members;
        this.projects=projects;
        this.progress=progress;
    }
    public Task require(Long projectId, Long taskId) {
        return tasks.findByIdAndProject_Id(taskId, projectId).orElseThrow(() -> ApiException.notFound("작업"));
    }
    /** 담당자나 미배정으로 거른 작업 목록. 둘 다 지정하지 않으면 전체를 돌려준다. */
    public List<TaskDtos.View> list(Long projectId, Long assigneeId, boolean unassigned) {
        projects.require(projectId);
        if (assigneeId != null && unassigned) {
            throw ApiException.badRequest("담당자와 미배정 필터는 함께 사용할 수 없습니다.");
        }
        if (assigneeId != null && members.findByIdAndProject_Id(assigneeId, projectId).isEmpty()) {
            throw ApiException.badRequest("담당자는 해당 프로젝트의 팀원이어야 합니다.");
        }
        List<Task> found = unassigned ? tasks.findByProject_IdAndAssigneeIsNullOrderByIdAsc(projectId)
                : assigneeId != null ? tasks.findByProject_IdAndAssignee_IdOrderByIdAsc(projectId, assigneeId)
                : tasks.findByProject_IdOrderByIdAsc(projectId);
        return found.stream().map(TaskDtos.View::from).toList();
    }
    @Transactional
    public TaskDtos.View create(Long projectId, TaskDtos.Create input) {
        var project = projects.lock(projectId);
        if (input.optimisticHours() > input.likelyHours() || input.likelyHours() > input.pessimisticHours()) {
            throw ApiException.badRequest("예상 시간은 낙관 ≤ 보통 ≤ 비관 순서여야 합니다.");
        }
        Member assignee = (input.assigneeId()==null) ? null : members.findByIdAndProject_Id(input.assigneeId(), projectId)
                .orElseThrow(() -> ApiException.badRequest("담당자는 해당 프로젝트의 팀원이어야 합니다."));
        Task task = tasks.save(new Task(project, assignee, input.title().trim(),
                input.optimisticHours(), input.likelyHours(), input.pessimisticHours(),
                input.category() == null || input.category().isBlank() ? null : input.category().trim(), input.priority()));
        risk.record(projectId, "작업 추가: " + task.getTitle());
        return TaskDtos.View.from(task);
    }

    @Transactional
    public TaskDtos.View changeAssignee(Long projectId, Long taskId, TaskDtos.ChangeAssignee input) {
        projects.lock(projectId);
        Task task = require(projectId, taskId);
        Member assignee = null;
        if (input.assigneeId()!=null) {
            assignee = members.findByIdAndProject_Id(input.assigneeId(), projectId).orElse(null);
            if (assignee==null) {
                throw ApiException.badRequest("담당자는 해당 프로젝트의 팀원이어야 합니다.");
            }
        }
        if (!Objects.equals(task.getAssigneeId(), input.assigneeId())) {
            task.changeAssignee(assignee);
            risk.record(projectId, "담당자 변경: " + task.getTitle());
        }
        return TaskDtos.View.from(task);
    }

    @Transactional
    public TaskDtos.View update(Long projectId, Long taskId, TaskDtos.Update input) {
        projects.lock(projectId);
        Task task=require(projectId, taskId);
        if (input.optimisticHours()>input.likelyHours() || input.likelyHours()>input.pessimisticHours()){
            throw ApiException.badRequest("예상 시간은 낙관 ≤ 보통 ≤ 비관 순서여야 합니다.");
        }
        task.updateInfo(input.title().trim(), input.optimisticHours(), input.likelyHours(), input.pessimisticHours());
        risk.record(projectId, "작업 수정: " + task.getTitle());
        return TaskDtos.View.from(task);
    }

    @Transactional
    public void delete(Long projectId, Long taskId) {
        projects.lock(projectId);
        Task task=require(projectId, taskId);
        boolean hasProgress=progress.existsByTask_Id(taskId);
        if(hasProgress){
            throw new ApiException(HttpStatus.CONFLICT, "진행률 기록이 있는 작업은 삭제할 수 없습니다.");
        }
        if (dependencies.existsBySuccessor_IdOrPredecessor_Id(taskId, taskId)) {
            throw new ApiException(HttpStatus.CONFLICT, "선행·후행 연결이 있는 작업은 삭제할 수 없습니다.");
        }
        tasks.delete(task);
        risk.record(projectId, "작업 삭제: " + task.getTitle());
    }

    @Transactional
    public TaskDtos.View changeExcluded(Long projectId, Long taskId, TaskDtos.ChangeExcluded input) {
        projects.lock(projectId);
        Task task=require(projectId, taskId);
        if (task.isExcluded()!=input.excluded()) {
            task.changeExcluded(input.excluded());
            risk.record(projectId, (input.excluded() ? "작업 제외: " : "작업 다시 포함: ") + task.getTitle());
        }
        return TaskDtos.View.from(task);
    }
}
