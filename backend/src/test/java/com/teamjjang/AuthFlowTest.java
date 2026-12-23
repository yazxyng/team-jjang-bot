package com.teamjjang;

import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:auth;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
class AuthFlowTest {
    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;
    @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    private HttpResponse<String> send(String token, String method, String path, Object body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        if (token != null) request.header("Authorization", "Bearer " + token);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
    private int status(String token, String method, String path, Object body) throws Exception { return send(token, method, path, body).statusCode(); }
    private JsonNode read(HttpResponse<String> response) { return json.readTree(response.body()); }
    private static Map<String, String> account(String username, String password) { return Map.of("username", username, "password", password); }
    private long project(String token, String name) throws Exception {
        return read(send(token, "POST", "/api/projects", Map.of("name", name, "description", "", "deadline", LocalDate.now().plusDays(30).toString()))).get("id").asLong();
    }

    @Test void signsUpLogsInAndLogsOut() throws Exception {
        var signedUp = send(null, "POST", "/api/auth/signup", account("Yeryung_1", "password123"));
        assertThat(signedUp.statusCode()).isEqualTo(201);
        assertThat(read(signedUp).get("username").asText()).isEqualTo("yeryung_1");
        assertThat(status(null, "POST", "/api/auth/signup", account("yeryung_1", "password999"))).isEqualTo(409);
        var login = send(null, "POST", "/api/auth/login", account(" YERYUNG_1", "password123"));
        assertThat(login.statusCode()).isEqualTo(200);
        String token = read(login).get("token").asText();
        assertThat(status(token, "GET", "/api/projects", null)).isEqualTo(200);
        assertThat(status(token, "POST", "/api/auth/logout", null)).isEqualTo(204);
        assertThat(status(token, "GET", "/api/projects", null)).isEqualTo(401);
        assertThat(status(read(signedUp).get("token").asText(), "GET", "/api/projects", null)).isEqualTo(200);
        var row = jdbc.queryForMap("select password_hash from team_jjang.app_users where username = 'yeryung_1'");
        assertThat(row.get("password_hash").toString()).startsWith("$2").doesNotContain("password123");
        assertThat(jdbc.queryForObject("select count(*) from team_jjang.login_sessions where token_hash = ?", Integer.class, token)).isZero();
    }
    @Test void rejectsInvalidAccounts() throws Exception {
        for (var body : List.of(account("abc", "password123"), account("a".repeat(21), "password123"), account("한글아이디", "password123"),
                account("has space", "password123"), account("valid_id", "short12"), account("valid_id", "a".repeat(65)), account("valid_id", "가".repeat(30)), Map.of())) {
            assertThat(status(null, "POST", "/api/auth/signup", body)).as(body.toString()).isEqualTo(400);
        }
        assertThat(status(null, "POST", "/api/auth/login", Map.of())).isEqualTo(400);
    }
    @Test void hidesWhetherAnIdExistsAndLimitsRepeatedFailures() throws Exception {
        TestLogin.signUp(port, "locked_id");
        var wrong = send(null, "POST", "/api/auth/login", account("locked_id", "wrong-password"));
        var missing = send(null, "POST", "/api/auth/login", account("missing_id", "wrong-password"));
        assertThat(wrong.statusCode()).isEqualTo(401);
        assertThat(missing.statusCode()).isEqualTo(401);
        assertThat(wrong.body()).isEqualTo(missing.body());
        for (int i = 1; i < 10; i++) assertThat(status(null, "POST", "/api/auth/login", account("locked_id", "wrong-password"))).isEqualTo(401);
        assertThat(status(null, "POST", "/api/auth/login", account("locked_id", "password123"))).isEqualTo(429);
    }
    @Test void expiresOldSessions() throws Exception {
        String token = TestLogin.signUp(port, "expired_id");
        jdbc.update("update team_jjang.login_sessions set expires_at = current_timestamp - interval '1' minute where user_id = (select id from team_jjang.app_users where username = 'expired_id')");
        assertThat(status(token, "GET", "/api/projects", null)).isEqualTo(401);
        assertThat(status("", "GET", "/api/projects", null)).isEqualTo(401);
    }
    @Test void showsOnlyMyProjectsAndInvitesTeammates() throws Exception {
        String owner = TestLogin.signUp(port, "owner_id"), mate = TestLogin.signUp(port, "mate_id");
        long id = project(owner, "우리 프로젝트");
        project(mate, "다른 프로젝트");
        assertThat(read(send(owner, "GET", "/api/projects", null)).size()).isEqualTo(1);
        assertThat(status(mate, "GET", "/api/projects/" + id, null)).isEqualTo(404);
        assertThat(status(mate, "POST", "/api/projects/" + id + "/invite", null)).isEqualTo(404);
        String code = read(send(owner, "POST", "/api/projects/" + id + "/invite", null)).get("code").asText();
        assertThat(read(send(owner, "POST", "/api/projects/" + id + "/invite", null)).get("code").asText()).isEqualTo(code);
        assertThat(status(null, "GET", "/api/invites/" + code, null)).isEqualTo(401);
        assertThat(read(send(mate, "GET", "/api/invites/" + code, null)).get("projectName").asText()).isEqualTo("우리 프로젝트");
        assertThat(status(mate, "GET", "/api/projects/" + id, null)).isEqualTo(404);
        for (int i = 0; i < 2; i++) assertThat(read(send(mate, "POST", "/api/invites/" + code, null)).get("id").asLong()).isEqualTo(id);
        assertThat(status(mate, "GET", "/api/projects/" + id + "/members", null)).isEqualTo(200);
        assertThat(read(send(mate, "GET", "/api/projects", null)).size()).isEqualTo(2);
        assertThat(status(mate, "POST", "/api/invites/wrong-code", null)).isEqualTo(404);
    }
    /** 나중에 추가한 API도 검사에서 빠지지 않도록 등록된 주소를 모두 돌며 확인한다. */
    @Test void protectsEveryApi() throws Exception {
        String owner = TestLogin.signUp(port, "guard_owner"), outsider = TestLogin.signUp(port, "guard_other");
        long id = project(owner, "비공개");
        int checked = 0;
        for (var info : mappings.getHandlerMethods().keySet()) {
            for (String pattern : info.getPatternValues()) {
                if (!pattern.startsWith("/api/") || pattern.equals("/api/auth/signup") || pattern.equals("/api/auth/login")) continue;
                String path = pattern.replaceFirst("^/api/projects/\\{[^}]+}", "/api/projects/" + id).replaceAll("\\{[^}]+}", "1");
                for (var method : info.getMethodsCondition().getMethods()) {
                    assertThat(status(null, method.name(), path, Map.of())).as(method + " " + path).isEqualTo(401);
                    if (pattern.startsWith("/api/projects/{")) {
                        assertThat(status(outsider, method.name(), path, Map.of())).as(method + " " + path).isEqualTo(404);
                        checked++;
                    }
                }
            }
        }
        assertThat(checked).isGreaterThan(20);
        assertThat(status(outsider, "GET", "/api/projects/0x" + Long.toHexString(id), null)).isEqualTo(400);
        assertThat(status(outsider, "GET", "/api/projects/%20" + id, null)).isEqualTo(400);
    }
    @Test void allowsTheLoginHeaderFromReact() throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/projects"))
                .header("Origin", "http://localhost:5173").header("Access-Control-Request-Method", "GET").header("Access-Control-Request-Headers", "authorization")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        var denied = client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/projects")).header("Origin", "http://localhost:5173").build(), HttpResponse.BodyHandlers.ofString());
        assertThat(denied.statusCode()).isEqualTo(401);
        assertThat(denied.headers().firstValue("Access-Control-Allow-Origin")).contains("http://localhost:5173");
    }
}
