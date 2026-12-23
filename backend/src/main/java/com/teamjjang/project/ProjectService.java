package com.teamjjang.project;

import com.teamjjang.common.*;
import com.teamjjang.risk.RiskService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projects;
    private final ProjectUserRepository users;
    private final RiskService risk;
    private final Clock clock;
    public ProjectService(ProjectRepository projects, ProjectUserRepository users, RiskService risk, Clock clock) {
        this.projects = projects; this.users = users; this.risk = risk; this.clock = clock;
    }
    public Project require(Long id) {
        return projects.findById(id).orElseThrow(() -> ApiException.notFound("프로젝트"));
    }
    /** 계획을 바꾸는 요청을 프로젝트 단위로 차례대로 처리한다. 트랜잭션의 첫 조회로 호출한다. */
    @Transactional
    public Project lock(Long id) {
        return projects.findLockedById(id).orElseThrow(() -> ApiException.notFound("프로젝트"));
    }
    public List<ProjectDtos.View> list(Long userId) {
        return users.findProjects(userId).stream().map(ProjectDtos.View::from).toList();
    }
    public ProjectDtos.View get(Long id) {
        return ProjectDtos.View.from(require(id));
    }
    @Transactional
    public ProjectDtos.View create(ProjectDtos.Create input, Long userId) {
        return ProjectDtos.View.from(save(new Project(input.name().trim(), input.description(), input.deadline(), input.type()), userId));
    }
    /** 만든 사람이 바로 볼 수 있도록 함께 등록한다. */
    @Transactional
    public Project save(Project project, Long userId) {
        projects.save(project);
        users.save(new ProjectUser(project, userId));
        return project;
    }
    @Transactional
    public ProjectDtos.View update(Long id, ProjectDtos.Update input){
        Project project=lock(id);
        project.updateInfo(input.name().trim(), input.description().trim());
        return ProjectDtos.View.from(project);
    }
    @Transactional
    public ProjectDtos.View changeDeadline(Long id, ProjectDtos.ChangeDeadline input) {
        Project project = lock(id);
        if (input.deadline().isBefore(LocalDate.now(clock))) {
            throw ApiException.badRequest("마감일은 오늘 또는 미래 날짜여야 합니다.");
        }
        if (!input.deadline().equals(project.getDeadline())) {
            project.changeDeadline(input.deadline());
            risk.record(id, "마감일 변경");
        }
        return ProjectDtos.View.from(project);
    }

}
