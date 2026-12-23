package com.teamjjang.project;

import com.teamjjang.common.*;
import com.teamjjang.risk.RiskService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projects;
    private final RiskService risk;
    private final Clock clock;
    public ProjectService(ProjectRepository projects, RiskService risk, Clock clock) {
        this.projects = projects; this.risk = risk; this.clock = clock;
    }
    public Project require(Long id) {
        return projects.findById(id).orElseThrow(() -> ApiException.notFound("프로젝트"));
    }
    /** 계획을 바꾸는 요청을 프로젝트 단위로 차례대로 처리한다. 트랜잭션의 첫 조회로 호출한다. */
    @Transactional
    public Project lock(Long id) {
        return projects.findLockedById(id).orElseThrow(() -> ApiException.notFound("프로젝트"));
    }
    public List<ProjectDtos.View> list() {
        return projects.findAll(Sort.by("id")).stream().map(ProjectDtos.View::from).toList();
    }
    public ProjectDtos.View get(Long id) {
        return ProjectDtos.View.from(require(id));
    }
    @Transactional
    public ProjectDtos.View create(ProjectDtos.Create input) {
        return ProjectDtos.View.from(projects.save(new Project(input.name().trim(), input.description(), input.deadline(), input.type())));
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
