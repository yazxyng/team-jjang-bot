package com.teamjjang.project;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "projects")
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 2000)
    private String description;
    @Column(nullable = false)
    private LocalDate deadline;
    // 기존 행에는 값이 없으므로 null을 허용하고 getter에서 ETC로 읽는다.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ProjectType type;
    /** 초대 링크를 처음 만들 때 채운다. */
    @Column(length = 32)
    private String inviteCode;
    protected Project() {}
    public Project(String name, String description, LocalDate deadline, ProjectType type) {
        this.name = name; this.description = description; this.deadline = deadline; this.type = type;
    }
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public LocalDate getDeadline() {
        return deadline;
    }
    public ProjectType getType() {
        return type == null ? ProjectType.ETC : type;
    }
    public String getInviteCode() {
        return inviteCode;
    }
    public void assignInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
    public void updateInfo(String name, String description){
        this.name=name;
        this.description=description;
    }
    public void changeDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
