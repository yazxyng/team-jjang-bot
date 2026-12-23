package com.teamjjang.plan;

import com.teamjjang.common.ApiException;
import com.teamjjang.member.MemberRepository;
import com.teamjjang.progress.TaskProgress;
import com.teamjjang.progress.TaskProgressRepository;
import com.teamjjang.project.ProjectRepository;
import com.teamjjang.task.TaskDependencyRepository;
import com.teamjjang.task.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** 호출한 쪽의 트랜잭션 안에서 계획 전체를 읽는다. */
@Component
public class PlanReader {
    private final ProjectRepository projects;
    private final MemberRepository members;
    private final TaskRepository tasks;
    private final TaskProgressRepository progress;
    private final TaskDependencyRepository dependencies;
    private final Clock clock;
    public PlanReader(ProjectRepository projects, MemberRepository members, TaskRepository tasks,
                      TaskProgressRepository progress, TaskDependencyRepository dependencies, Clock clock) {
        this.projects = projects; this.members = members; this.tasks = tasks;
        this.progress = progress; this.dependencies = dependencies; this.clock = clock;
    }
    public PlanState read(Long projectId) {
        var project = projects.findById(projectId).orElseThrow(() -> ApiException.notFound("프로젝트"));
        return new PlanState(project, members.findByProject_IdOrderByIdAsc(projectId), tasks.findByProject_IdOrderByIdAsc(projectId),
                progress.findLatestByProject(projectId).stream().collect(Collectors.toMap(TaskProgress::getTaskId, Function.identity())),
                dependencies.findByProject(projectId).stream().map(PlanState::toEdge).toList(), LocalDate.now(clock));
    }
}
