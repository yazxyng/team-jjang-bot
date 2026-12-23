package com.teamjjang.project;

import jakarta.persistence.*;

/** 이 프로젝트를 볼 수 있는 로그인 계정. */
@Entity
@Table(name = "project_users", uniqueConstraints = @UniqueConstraint(name = "uk_project_users", columnNames = {"project_id", "user_id"}))
public class ProjectUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @Column(nullable = false)
    private Long userId;
    protected ProjectUser() {}
    public ProjectUser(Project project, Long userId) { this.project = project; this.userId = userId; }
}
