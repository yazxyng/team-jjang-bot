package com.teamjjang.progress;

import com.teamjjang.common.ApiException;
import com.teamjjang.project.ProjectService;
import com.teamjjang.risk.RiskService;
import com.teamjjang.task.TaskService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskProgressService {
    private final TaskProgressRepository progress;
    private final TaskService tasks;
    private final ProjectService projects;
    private final RiskService risk;
    public TaskProgressService(TaskProgressRepository progress, TaskService tasks, ProjectService projects, RiskService risk) {
        this.progress = progress; this.tasks = tasks; this.projects = projects; this.risk = risk;
    }
    public List<TaskProgressDtos.View> list(Long projectId, Long taskId) {
        tasks.require(projectId, taskId);
        return progress.findByTask_IdOrderByIdDesc(taskId).stream().map(TaskProgressDtos.View::from).toList();
    }
    @Transactional
    public TaskProgressDtos.View create(Long projectId, Long taskId, TaskProgressDtos.Create input) {
        projects.lock(projectId);
        var task = tasks.require(projectId, taskId);
        if (input.percent() == 100 && input.remainingHours() != null) {
            throw ApiException.badRequest("완료한 작업에는 남은 시간을 입력할 수 없습니다.");
        }
        var saved = progress.save(new TaskProgress(task, input.percent(), input.note(), input.remainingHours()));
        risk.record(projectId, (input.percent() == 100 ? "완료: " : "진행 업데이트: ") + task.getTitle());
        return TaskProgressDtos.View.from(saved);
    }
}
