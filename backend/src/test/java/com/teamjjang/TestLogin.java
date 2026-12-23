package com.teamjjang;

import java.net.URI;
import java.net.http.*;
import tools.jackson.databind.ObjectMapper;

final class TestLogin {
    private TestLogin() {}
    static String signUp(int port, String username) throws Exception {
        var response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/auth/signup"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"username\":\"" + username + "\",\"password\":\"password123\"}")).build(),
                HttpResponse.BodyHandlers.ofString());
        return new ObjectMapper().readTree(response.body()).get("token").asText();
    }
}
