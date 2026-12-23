package com.teamjjang.auth;

import jakarta.persistence.*;
import java.time.Instant;

/** DB가 유출돼도 로그인에 쓸 수 없도록 토큰의 해시만 저장한다. */
@Entity
@Table(name = "login_sessions")
public class LoginSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false, length = 64)
    private String tokenHash;
    @Column(nullable = false)
    private Instant expiresAt;
    protected LoginSession() {}
    public LoginSession(Long userId, String tokenHash, Instant expiresAt) {
        this.userId = userId; this.tokenHash = tokenHash; this.expiresAt = expiresAt;
    }
    public Long getUserId() { return userId; }
}
