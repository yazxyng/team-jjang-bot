package com.teamjjang;

import com.teamjjang.risk.DailyRiskCheck;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.*;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:planflow;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
class PlanFlowTest {
    /** 날짜가 지난 상황을 시험하기 위한 시계. */
    static class MovableClock extends Clock {
        Duration offset = Duration.ZERO;
        @Override public ZoneId getZone() { return ZoneId.of("Asia/Seoul"); }
        @Override public Clock withZone(ZoneId zone) { throw new UnsupportedOperationException(); }
        @Override public Instant instant() { return Instant.now().plus(offset); }
    }
    @TestConfiguration static class Config {
        @Bean @Primary MovableClock movableClock() { return new MovableClock(); }
    }
    @LocalServerPort int port;
    @Autowired MovableClock clock;
    @Autowired DailyRiskCheck daily;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @AfterEach void resetClock() { clock.offset = Duration.ZERO; }

    private static String token;
    private HttpResponse<String> send(String method, String path, Object body) throws Exception {
        if (token == null) token = TestLogin.signUp(port, "plan_test");
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/projects" + path))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build(), HttpResponse.BodyHandlers.ofString());
    }
    private JsonNode ok(String method, String path, Object body, int status) throws Exception {
        var response = send(method, path, body);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
        return response.body().isEmpty() ? null : json.readTree(response.body());
    }
    private JsonNode get(String path) throws Exception { return ok("GET", path, null, 200); }
    private static Map<String, Object> member(String name, String role, int confidence) {
        return Map.of("name", name, "role", role, "confidence", confidence, "dailyHours", 2);
    }
    private static Map<String, Object> setupBody(int days, Object members) {
        return Map.of("name", "공모전", "description", "", "deadline", LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(days).toString(),
                "type", "CONTEST", "members", members);
    }
    private String setup(int days) throws Exception {
        return "/" + ok("POST", "/setup", setupBody(days, List.of(member("민준", "기획", 4), member("서준", "개발", 3), member("유나", "디자인", 5))), 201).get("id").asLong();
    }
    private String emptyProject(int days) throws Exception {
        return "/" + ok("POST", "", Map.of("name", "빈 프로젝트", "description", "",
                "deadline", LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(days).toString()), 201).get("id").asLong();
    }
    private long task(String project, String title, Long assignee, int hours, String priority) throws Exception {
        Map<String, Object> body = new HashMap<>(Map.of("title", title, "optimisticHours", hours, "likelyHours", hours, "pessimisticHours", hours, "priority", priority));
        body.put("assigneeId", assignee);
        return ok("POST", project + "/tasks", body, 201).get("id").asLong();
    }
    private long addMember(String project, String name) throws Exception {
        return ok("POST", project + "/members", member(name, "개발", 3), 201).get("id").asLong();
    }
    private JsonNode link(String project, long task, long predecessor, boolean overlap) throws Exception {
        return ok("POST", project + "/tasks/" + task + "/dependencies", Map.of("predecessorTaskId", predecessor, "overlapAllowed", overlap), 201);
    }
    private int probability(String project) throws Exception { return get(project + "/overview").get("forecast").get("probability").asInt(); }

    @Test void setupCreatesAssignedPlanWithForecast() throws Exception {
        JsonNode overview = get(setup(21) + "/overview");
        assertThat(overview.get("tasks").size()).isEqualTo(9);
        for (JsonNode task : overview.get("tasks")) assertThat(task.get("assigneeId").isNull()).isFalse();
        Set<Long> owners = new HashSet<>();
        overview.get("tasks").forEach(task -> owners.add(task.get("assigneeId").asLong()));
        assertThat(owners).hasSize(3);
        assertThat(overview.get("forecast").get("probability").asInt()).isBetween(1, 99);
        assertThat(overview.get("forecast").get("unassignedTasks").asInt()).isZero();
        assertThat(overview.get("tasks").get(0).get("status").asText()).isEqualTo("READY");
        assertThat(overview.get("tasks").get(8).get("status").asText()).isEqualTo("WAITING");
    }
    @Test void invalidSetupLeavesNothingBehind() throws Exception {
        int before = get("").size();
        for (Object members : new Object[] {List.of(), List.of(member("", "기획", 3)), List.of(member("A", "기획", 6))}) {
            assertThat(send("POST", "/setup", setupBody(10, members)).statusCode()).isEqualTo(400);
        }
        assertThat(get("").size()).isEqualTo(before);
    }
    @Test void everyTypeHasAWorkingTemplate() throws Exception {
        for (String type : List.of("CONTEST", "ASSESSMENT", "PRESENTATION", "ETC")) {
            Map<String, Object> body = new HashMap<>(setupBody(20, List.of(member("A", "기획", 3))));
            body.put("type", type);
            long id = ok("POST", "/setup", body, 201).get("id").asLong();
            assertThat(get("/" + id + "/overview").get("tasks").size()).isGreaterThanOrEqualTo(5);
        }
    }
    @Test void generateKeepsExistingTasksAndAssignees() throws Exception {
        String project = emptyProject(10);
        assertThat(get(project + "/overview").get("forecast").isNull()).isTrue();
        assertThat(send("POST", project + "/plan", null).statusCode()).isEqualTo(400);
        assertThat(send("GET", project + "/rescue", null).statusCode()).isEqualTo(400);
        long a = addMember(project, "A"), b = addMember(project, "B");
        task(project, "정해진 작업", a, 10, "MUST");
        task(project, "미배정 작업", null, 2, "MUST");
        JsonNode tasks = ok("POST", project + "/plan", null, 200).get("tasks");
        assertThat(tasks.size()).isEqualTo(2);
        assertThat(tasks.get(0).get("assigneeId").asLong()).isEqualTo(a);
        assertThat(tasks.get(1).get("assigneeId").asLong()).isEqualTo(b);
    }
    @Test void progressChangesForecastAndHistory() throws Exception {
        String project = emptyProject(4);
        long a = addMember(project, "A");
        long task = task(project, "제작", a, 8, "MUST");
        assertThat(probability(project)).isEqualTo(99);
        String progress = project + "/tasks/" + task + "/progress";
        ok("POST", progress, Map.of("percent", 10, "note", "생각보다 오래 걸림", "remainingHours", 20), 201);
        JsonNode forecast = get(project + "/overview").get("forecast");
        assertThat(forecast.get("probability").asInt()).isZero();
        assertThat(forecast.get("previousProbability").asInt()).isEqualTo(99);
        assertThat(forecast.get("level").asText()).isEqualTo("DANGER");
        JsonNode latest = get(project + "/risk-history").get(0);
        assertThat(latest.get("change").asInt()).isEqualTo(-99);
        assertThat(latest.get("reason").asText()).contains("제작");
        assertThat(send("POST", progress, Map.of("percent", 100, "note", "", "remainingHours", 3)).statusCode()).isEqualTo(400);
        ok("POST", progress, Map.of("percent", 100, "note", ""), 201);
        assertThat(probability(project)).isEqualTo(100);
        assertThat(get(project + "/today").size()).isZero();
        assertThat(get(project + "/rescue").get("options").size()).isZero();
    }
    @Test void rescueAppliesEachKindOfOptionAsPredicted() throws Exception {
        String project = emptyProject(4); // 5일 × 2시간 = 한 사람당 10시간
        long a = addMember(project, "A");
        addMember(project, "B");
        long first = task(project, "조사", a, 6, "MUST");
        long second = task(project, "제작", a, 6, "MUST");
        long extra = task(project, "꾸미기", a, 6, "COULD");
        link(project, second, first, true);
        assertThat(probability(project)).isZero();
        Set<String> applied = new HashSet<>();
        for (int round = 0; round < 4 && probability(project) < 99; round++) {
            JsonNode options = get(project + "/rescue").get("options");
            assertThat(options.size()).isBetween(1, 3);
            JsonNode option = options.get(0);
            applied.add(option.get("type").asText());
            JsonNode result = ok("POST", project + "/rescue/apply", Map.of("optionId", option.get("id").asText()), 200);
            assertThat(probability(project)).isEqualTo(option.get("probability").asInt()).isEqualTo(result.get("after").asInt());
            assertThat(send("POST", project + "/rescue/apply", Map.of("optionId", option.get("id").asText())).statusCode()).isEqualTo(409);
        }
        assertThat(probability(project)).isEqualTo(99);
        assertThat(applied).isNotEmpty();
        assertThat(ok("PATCH", project + "/tasks/" + extra + "/excluded", Map.of("excluded", false), 200).get("excluded").asBoolean()).isFalse();
    }
    @Test void parallelOptionRewritesDependencies() throws Exception {
        String project = emptyProject(4);
        long a = addMember(project, "A"), b = addMember(project, "B");
        long first = task(project, "기획", a, 8, "MUST"), second = task(project, "디자인", b, 8, "MUST"), last = task(project, "제출", b, 1, "MUST");
        link(project, second, first, true);
        link(project, last, second, false);
        assertThat(probability(project)).isZero();
        String id = "PARALLEL:" + first + ":" + second;
        List<String> ids = new ArrayList<>();
        get(project + "/rescue").get("options").forEach(option -> ids.add(option.get("id").asText()));
        assertThat(ids).contains(id);
        ok("POST", project + "/rescue/apply", Map.of("optionId", id), 200);
        assertThat(get(project + "/tasks/" + second + "/dependencies").size()).isZero();
        assertThat(get(project + "/tasks/" + last + "/dependencies").size()).isEqualTo(2);
        assertThat(probability(project)).isEqualTo(99);
    }
    @Test void excludingAMiddleTaskKeepsTheOrderAroundIt() throws Exception {
        String project = emptyProject(30);
        long a = addMember(project, "A");
        long first = task(project, "1", a, 2, "MUST"), middle = task(project, "2", a, 2, "COULD"), last = task(project, "3", a, 2, "MUST");
        link(project, middle, first, false);
        link(project, last, middle, false);
        ok("PATCH", project + "/tasks/" + middle + "/excluded", Map.of("excluded", true), 200);
        JsonNode tasks = get(project + "/overview").get("tasks");
        assertThat(tasks.get(1).get("status").asText()).isEqualTo("EXCLUDED");
        assertThat(tasks.get(2).get("status").asText()).isEqualTo("WAITING");
        JsonNode today = get(project + "/today");
        assertThat(today.size()).isEqualTo(1);
        assertThat(today.get(0).get("share").asInt()).isEqualTo(100);
    }
    @Test void validatesDependencies() throws Exception {
        String project = emptyProject(10), other = emptyProject(10);
        long a = task(project, "A", null, 1, "MUST"), b = task(project, "B", null, 1, "MUST"), c = task(project, "C", null, 1, "MUST");
        long foreign = task(other, "X", null, 1, "MUST");
        String path = project + "/tasks/" + a + "/dependencies";
        assertThat(get(path).size()).isZero();
        link(project, b, a, false);
        assertThat(link(project, c, b, false).get("predecessorTaskId").asLong()).isEqualTo(b);
        assertThat(send("POST", path, Map.of("predecessorTaskId", a)).statusCode()).isEqualTo(400);
        assertThat(send("POST", path, Map.of("predecessorTaskId", 0)).statusCode()).isEqualTo(400);
        assertThat(send("POST", path, Map.of()).statusCode()).isEqualTo(400);
        assertThat(send("POST", path, Map.of("predecessorTaskId", foreign)).statusCode()).isEqualTo(404);
        assertThat(send("POST", path, Map.of("predecessorTaskId", c)).statusCode()).isEqualTo(409);
        assertThat(send("POST", project + "/tasks/" + b + "/dependencies", Map.of("predecessorTaskId", a)).statusCode()).isEqualTo(409);
        assertThat(get(path).size()).isZero();
        assertThat(send("DELETE", project + "/tasks/" + a, null).statusCode()).isEqualTo(409);
        ok("DELETE", project + "/tasks/" + b + "/dependencies/" + a, null, 204);
        assertThat(send("DELETE", project + "/tasks/" + b + "/dependencies/" + a, null).statusCode()).isEqualTo(404);
        ok("DELETE", project + "/tasks/" + a, null, 204);
    }
    @Test void passingDaysLowerForecastAndRaiseSignals() throws Exception {
        String project = emptyProject(9);
        long a = addMember(project, "A");
        addMember(project, "할 일 없는 팀원");
        task(project, "제작", a, 12, "MUST");
        assertThat(probability(project)).isEqualTo(99);
        JsonNode before = get(project + "/signals");
        assertThat(before.get(1).get("level").asInt()).isZero();
        assertThat(before.get(1).get("trend").isNull()).isTrue();
        assertThat(before.get(2).get("members").asInt()).isEqualTo(1);
        clock.offset = Duration.ofDays(6);
        daily.run();
        assertThat(probability(project)).isZero();
        JsonNode history = get(project + "/risk-history");
        assertThat(history.get(0).get("reason").asText()).isEqualTo("하루 경과");
        JsonNode after = get(project + "/signals");
        assertThat(after.get(0).get("level").asInt()).isEqualTo(2);
        assertThat(after.get(1).get("level").asInt()).isEqualTo(2);
        assertThat(after.get(1).get("trend").asInt()).isEqualTo(2);
        int size = history.size();
        daily.run();
        assertThat(get(project + "/risk-history").size()).isEqualTo(size);
    }
    @Test void changesOnlyTheDeadlineAndRecordsTheNewRisk() throws Exception {
        String project = setup(60);
        JsonNode before = get(project), members = get(project + "/members"), tasks = get(project + "/tasks");
        int history = get(project + "/risk-history").size(), probability = probability(project);
        String today = LocalDate.now(clock).toString();
        JsonNode changed = ok("PATCH", project + "/deadline", Map.of("deadline", today), 200);
        assertThat(changed.get("deadline").asText()).isEqualTo(today);
        assertThat(get(project)).isEqualTo(changed);
        for (String field : List.of("id", "name", "description", "type")) assertThat(changed.get(field)).isEqualTo(before.get(field));
        assertThat(get(project + "/members")).isEqualTo(members);
        assertThat(get(project + "/tasks")).isEqualTo(tasks);
        assertThat(probability(project)).isLessThan(probability);
        JsonNode recorded = get(project + "/risk-history");
        assertThat(recorded.size()).isEqualTo(history + 1);
        assertThat(recorded.get(0).get("reason").asText()).isEqualTo("마감일 변경");
        ok("PATCH", project + "/deadline", Map.of("deadline", today), 200);
        assertThat(get(project + "/risk-history").size()).isEqualTo(history + 1);
        ok("PATCH", project, Map.of("name", "새 이름", "description", ""), 200);
        assertThat(get(project).get("deadline").asText()).isEqualTo(today);
    }
    @Test void rejectsInvalidDeadlinesAndKeepsTheOriginal() throws Exception {
        String project = emptyProject(10);
        JsonNode before = get(project);
        List<Object> bodies = new ArrayList<>(List.of(Map.of(), Collections.singletonMap("deadline", null)));
        for (Object value : List.of(LocalDate.now(clock).minusDays(1).toString(), "", "2099/12/31", "2099-02-30", "2099-12-31T00:00:00Z", "내일", 20991231)) {
            bodies.add(Map.of("deadline", value));
        }
        for (Object body : bodies) {
            var response = send("PATCH", project + "/deadline", body);
            assertThat(response.statusCode()).as(body + " → " + response.body()).isEqualTo(400);
        }
        assertThat(get(project)).isEqualTo(before);
        assertThat(send("PATCH", "/999999/deadline", Map.of("deadline", "2099-12-31")).statusCode()).isEqualTo(404);
    }
    @Test void judgesPastDeadlinesInKoreanTime() throws Exception {
        String project = emptyProject(10);
        // 한국은 자정을 넘겼지만 UTC로는 아직 전날인 시각.
        LocalDate tomorrow = LocalDate.now(clock).plusDays(1);
        clock.offset = Duration.between(Instant.now(), tomorrow.atTime(0, 30).atZone(clock.getZone()).toInstant());
        ok("PATCH", project + "/deadline", Map.of("deadline", tomorrow.minusDays(1).toString()), 400);
        ok("PATCH", project + "/deadline", Map.of("deadline", tomorrow.toString()), 200);
    }
    @Test void missingProjectsReturnNotFound() throws Exception {
        for (String path : List.of("/overview", "/today", "/rescue", "/risk-history", "/signals")) {
            assertThat(send("GET", "/999999" + path, null).statusCode()).isEqualTo(404);
        }
        assertThat(send("POST", "/999999/plan", null).statusCode()).isEqualTo(404);
    }
}
