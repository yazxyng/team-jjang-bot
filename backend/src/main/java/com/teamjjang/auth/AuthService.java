package com.teamjjang.auth;

import com.teamjjang.common.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** 비밀번호 해시 계산이 느리므로 DB 연결을 잡지 않도록 트랜잭션을 메서드 전체에 걸지 않는다. */
@Service
public class AuthService {
    private static final Duration SESSION_LENGTH = Duration.ofDays(30);
    private static final int MAX_FAILURES = 10;
    private static final Duration FAILURE_WINDOW = Duration.ofMinutes(10);
    private static final int BCRYPT_MAX_BYTES = 72;
    private record Failures(int count, Instant since) {}

    private final AppUserRepository users;
    private final LoginSessionRepository sessions;
    private final Clock clock;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();
    private final String unknownUserHash = encoder.encode(UUID.randomUUID().toString());
    /** 서버를 다시 켜면 초기화된다. */
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();
    public AuthService(AppUserRepository users, LoginSessionRepository sessions, Clock clock) {
        this.users = users; this.sessions = sessions; this.clock = clock;
    }

    public AuthDtos.Token signUp(AuthDtos.SignUp input) {
        if (tooLong(input.password())) throw ApiException.badRequest("비밀번호가 너무 깁니다. 영문과 숫자로 짧게 정해 주세요.");
        try {
            return open(users.saveAndFlush(new AppUser(normalize(input.username()), encoder.encode(input.password()), clock.instant())));
        } catch (DataIntegrityViolationException error) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
    }

    public AuthDtos.Token login(AuthDtos.Login input) {
        String username = normalize(input.username());
        Instant now = clock.instant();
        Failures recent = failures.get(username);
        if (recent != null && recent.count() >= MAX_FAILURES && now.isBefore(recent.since().plus(FAILURE_WINDOW))) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "로그인을 여러 번 실패했습니다. 10분 뒤에 다시 시도해 주세요.");
        }
        AppUser user = users.findByUsername(username).orElse(null);
        // 없는 아이디도 같은 시간이 걸리게 해, 응답 속도로 가입 여부를 알 수 없게 한다.
        boolean matches = !tooLong(input.password()) && encoder.matches(input.password(), user == null ? unknownUserHash : user.getPasswordHash());
        if (user == null || !matches) {
            recordFailure(username, now);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        failures.remove(username);
        sessions.deleteExpired(now);
        return open(user);
    }

    public void logout(String token) { sessions.deleteToken(hash(token)); }

    public Optional<Long> findUserId(String token) {
        return sessions.findByTokenHashAndExpiresAtAfter(hash(token), clock.instant()).map(LoginSession::getUserId);
    }

    private AuthDtos.Token open(AppUser user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new LoginSession(user.getId(), hash(token), clock.instant().plus(SESSION_LENGTH)));
        return new AuthDtos.Token(token, user.getUsername());
    }

    private void recordFailure(String username, Instant now) {
        if (username.length() > 20) return;
        if (failures.size() > 10_000) failures.values().removeIf(item -> !now.isBefore(item.since().plus(FAILURE_WINDOW)));
        failures.compute(username, (key, old) -> old == null || !now.isBefore(old.since().plus(FAILURE_WINDOW))
                ? new Failures(1, now) : new Failures(old.count() + 1, old.since()));
    }

    private static String normalize(String username) { return username.trim().toLowerCase(Locale.ROOT); }
    private static boolean tooLong(String password) { return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES; }
    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
