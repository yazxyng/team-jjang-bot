package com.teamjjang.auth;

import jakarta.persistence.*;
import java.time.Instant;

/** 로그인 계정. 프로젝트 안의 팀원(Member)과는 별개다. */
@Entity
@Table(name = "app_users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String username;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Column(nullable = false)
    private Instant createdAt;
    protected AppUser() {}
    public AppUser(String username, String passwordHash, Instant createdAt) {
        this.username = username; this.passwordHash = passwordHash; this.createdAt = createdAt;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}
