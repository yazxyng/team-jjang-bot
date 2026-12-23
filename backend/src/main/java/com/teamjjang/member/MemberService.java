package com.teamjjang.member;

import com.teamjjang.project.ProjectService;
import com.teamjjang.common.ApiException;
import com.teamjjang.risk.RiskService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository members;
    private final ProjectService projects;
    private final RiskService risk;
    public MemberService(MemberRepository members, ProjectService projects, RiskService risk) {
        this.members = members; this.projects = projects; this.risk = risk;
    }
    public List<MemberDtos.View> list(Long projectId) {
        projects.require(projectId);
        return members.findByProject_IdOrderByIdAsc(projectId).stream().map(MemberDtos.View::from).toList();
    }
    @Transactional
    public MemberDtos.View create(Long projectId, MemberDtos.Create input) {
        Member member = members.save(new Member(projects.lock(projectId), input.name().trim(), input.role().trim(),
                input.confidence(), input.dailyHours()));
        risk.record(projectId, "팀원 추가");
        return MemberDtos.View.from(member);
    }

    @Transactional
    public MemberDtos.View update(Long projectId, Long memberId, MemberDtos.Update input) {
        projects.lock(projectId);
        Member member=members.findByIdAndProject_Id(memberId, projectId).orElse(null);
        if (member==null) {
            throw ApiException.notFound("팀원");
        }

        String name=input.name().trim();
        String role=input.role().trim();
        member.updateInfo(name, role, input.confidence(), input.dailyHours());
        risk.record(projectId, "팀원 정보 변경");
        return MemberDtos.View.from(member);
    }
}
