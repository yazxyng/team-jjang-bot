package com.teamjjang.task;

import com.teamjjang.member.Member;
import com.teamjjang.project.Project;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private Member assignee;
    @Column(nullable = false, length = 200)
    private String title;
    // Whole working hours. Initial total estimate, not a remaining-time estimate.
    @Column(nullable = false)
    private int optimisticHours;
    @Column(nullable = false)
    private int likelyHours;
    @Column(nullable = false)
    private int pessimisticHours;

    // 아래 값은 기존 행에 없으므로 null을 허용하고 getter에서 기본값으로 읽는다.
    /** 자동 배정에서 팀원의 선호 역할과 비교하는 분야. */
    @Column(length = 50)
    private String category;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TaskPriority priority;
    private Boolean excluded;
    private Instant assignedAt;

    protected Task() {}
    public Task(Project project, Member assignee, String title, int optimisticHours, int likelyHours, int pessimisticHours, String category, TaskPriority priority) {
        if (optimisticHours < 1 || optimisticHours > likelyHours || likelyHours > pessimisticHours) {
            throw new IllegalArgumentException("Invalid three-point estimate");
        }
        this.project = project;
        changeAssignee(assignee);
        this.category = category;
        this.priority = priority;
        this.title = title;
        this.optimisticHours = optimisticHours;
        this.likelyHours = likelyHours;
        this.pessimisticHours = pessimisticHours;
    }
    public void updateInfo(String title, int optimisticHours, int likelyHours, int pessimisticHours) {
        this.title=title;
        this.optimisticHours=optimisticHours;
        this.likelyHours=likelyHours;
        this.pessimisticHours=pessimisticHours;
    }
    public void changeAssignee(Member assignee){
        this.assignee=assignee;
        this.assignedAt=assignee==null ? null : Instant.now();
    }
    public void changeExcluded(boolean excluded) {
        this.excluded=excluded;
    }
    public Long getId() {
        return id;
    }
    public Long getProjectId() {
        return project.getId();
    }
    public Long getAssigneeId() {
        return assignee == null ? null : assignee.getId();
    }
    public String getCategory() {
        return category;
    }
    public TaskPriority getPriority() {
        return priority == null ? TaskPriority.SHOULD : priority;
    }
    public boolean isExcluded() {
        return Boolean.TRUE.equals(excluded);
    }
    public Instant getAssignedAt() {
        return assignedAt;
    }
    public String getTitle() {
        return title;
    }
    public int getOptimisticHours() {
        return optimisticHours;
    }
    public int getLikelyHours() {
        return likelyHours;
    }
    public int getPessimisticHours() {
        return pessimisticHours;
    }
}
