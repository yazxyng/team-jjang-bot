package com.teamjjang.project;

import com.teamjjang.common.ApiException;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InviteService {
    public record Code(String code) {}
    public record Preview(String projectName) {}
    private final ProjectRepository projects;
    private final ProjectUserRepository users;
    private final ProjectService service;
    private final SecureRandom random = new SecureRandom();
    public InviteService(ProjectRepository projects, ProjectUserRepository users, ProjectService service) {
        this.projects = projects; this.users = users; this.service = service;
    }
    @Transactional
    public Code code(Long projectId) {
        Project project = service.lock(projectId);
        if (project.getInviteCode() == null) {
            byte[] bytes = new byte[18];
            random.nextBytes(bytes);
            project.assignInviteCode(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
        return new Code(project.getInviteCode());
    }
    public Preview preview(String code) { return new Preview(require(code).getName()); }
    /** 이미 참여한 사람이 다시 눌러도 같은 결과를 돌려준다. */
    @Transactional
    public ProjectDtos.View join(String code, Long userId) {
        Project project = service.lock(require(code).getId());
        if (!users.existsByProject_IdAndUserId(project.getId(), userId)) users.save(new ProjectUser(project, userId));
        return ProjectDtos.View.from(project);
    }
    private Project require(String code) {
        return projects.findByInviteCode(code).orElseThrow(() -> ApiException.notFound("초대 링크"));
    }
}
