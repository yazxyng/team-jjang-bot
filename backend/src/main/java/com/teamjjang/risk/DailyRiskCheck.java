package com.teamjjang.risk;

import com.teamjjang.project.ProjectRepository;
import com.teamjjang.project.ProjectService;
import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/** 아무 기록이 없어도 남은 날은 줄어든다. 날짜가 바뀌면 다시 계산해 이력에 남긴다. */
@Component
public class DailyRiskCheck {
    private static final Logger log = LoggerFactory.getLogger(DailyRiskCheck.class);
    private final ProjectRepository projects;
    private final ProjectService projectService;
    private final RiskService risk;
    private final TransactionTemplate transaction;
    private final Clock clock;
    public DailyRiskCheck(ProjectRepository projects, ProjectService projectService, RiskService risk,
                          TransactionTemplate transaction, Clock clock) {
        this.projects = projects; this.projectService = projectService; this.risk = risk;
        this.transaction = transaction; this.clock = clock;
    }
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Seoul")
    public void run() {
        // 어제 마감인 프로젝트까지 포함해 마감이 지난 결과도 한 번 남긴다.
        for (Long id : projects.findIdsOpenOn(LocalDate.now(clock).minusDays(1))) {
            try {
                transaction.executeWithoutResult(status -> {
                    projectService.lock(id);
                    risk.record(id, "하루 경과");
                });
            } catch (RuntimeException error) {
                log.warn("Daily risk check failed for project {}", id, error);
            }
        }
    }
}
