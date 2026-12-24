package com.krikbuzz.krikbuzz.match;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "app.jwt.secret=test-secret-test-secret-test-secret", "app.groq.key="})
class ContractTest {
    @Value("${local.server.port}") int port;
    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> call(String path, String body, String token) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body != null) req.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) req.header("Authorization", "Bearer " + token);
        return http.send(req.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void contractAndRules() throws Exception {
        assertEquals(200, call("/api/health", null, null).statusCode());
        assertEquals(401, call("/api/matches", null, null).statusCode());

        var signup = call("/api/auth/signup",
                "{\"email\":\"t@test.com\",\"password\":\"secret123\",\"name\":\"Test\"}", null);
        assertEquals(200, signup.statusCode());
        String token = signup.body().split("\"token\":\"")[1].split("\"")[0];

        assertTrue(call("/api/matches/demo/balls?since=0", null, token).body().contains("\"balls\""));
        assertEquals(403, call("/api/matches/demo/simulate", "{}", token).statusCode());
        assertEquals(422, call("/api/matches/demo/chat", "{\"text\":\"you idiot\"}", token).statusCode());
        for (int i = 0; i < 4; i++)
            assertEquals(200, call("/api/matches/demo/chat", "{\"text\":\"nice\"}", token).statusCode());
        assertEquals(429, call("/api/matches/demo/chat", "{\"text\":\"nice\"}", token).statusCode());
    }
}
