package com.teamjjang.auth;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.transaction.annotation.Transactional;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {
    Optional<LoginSession> findByTokenHashAndExpiresAtAfter(String tokenHash, Instant now);
    @Transactional @Modifying
    @Query("delete from LoginSession s where s.tokenHash = :tokenHash")
    void deleteToken(String tokenHash);
    @Transactional @Modifying
    @Query("delete from LoginSession s where s.expiresAt <= :now")
    void deleteExpired(Instant now);
}
