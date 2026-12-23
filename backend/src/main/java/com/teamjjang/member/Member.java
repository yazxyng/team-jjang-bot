package com.teamjjang.member;

import com.teamjjang.project.Project;
import jakarta.persistence.*;

/** A participant in one project; not an authentication account. */
@Entity
@Table(name = "members")
public class Member {
    public static final int DEFAULT_CONFIDENCE = 3;
    public static final int DEFAULT_DAILY_HOURS = 2;
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @Column(nullable = false, length = 50)
    private String name;
    @Column(nullable = false, length = 50)
    private String role;
    // 기존 행에는 값이 없으므로 null을 허용하고 getter에서 기본값으로 읽는다.
    private Integer confidence;
    private Integer dailyHours;
    protected Member() {}
    public Member(Project project, String name, String role, Integer confidence, Integer dailyHours) {
        this.project = project; this.name = name; this.role = role;
        this.confidence = confidence; this.dailyHours = dailyHours;
    }
    /** confidence와 dailyHours가 null이면 기존 값을 유지한다. */
    public void updateInfo(String name, String role, Integer confidence, Integer dailyHours) {
        this.name=name;
        this.role=role;
        if (confidence!=null) this.confidence=confidence;
        if (dailyHours!=null) this.dailyHours=dailyHours;
    }
    public Long getId() { return id; }
    public Long getProjectId() { return project.getId(); }
    public String getName() { return name; }
    public String getRole() { return role; }
    public int getConfidence() { return confidence == null ? DEFAULT_CONFIDENCE : confidence; }
    public int getDailyHours() { return dailyHours == null ? DEFAULT_DAILY_HOURS : dailyHours; }
}
