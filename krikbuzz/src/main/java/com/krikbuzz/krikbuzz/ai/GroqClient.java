package com.krikbuzz.krikbuzz.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Component
public class GroqClient {
    private final RestClient client;
    private final String model;

    public GroqClient(@Value("${app.groq.key}") String key, @Value("${app.groq.model}") String model) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        client = RestClient.builder().requestFactory(factory)
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader("Authorization", "Bearer " + key).build();
        this.model = model;
        System.out.println("GROQ KEY LOADED: " + !key.isBlank());
    }

    public String ask(String system, String user) {
        RuntimeException last = null;
        for (String m : new LinkedHashSet<>(List.of(model, "openai/gpt-oss-120b", "qwen/qwen3.8-27b"))) {
            try {
                var body = new HashMap<String, Object>(Map.of("model", m, "max_completion_tokens", 600,
                        "messages", List.of(Map.of("role", "system", "content", system),
                                Map.of("role", "user", "content", user))));
                if (m.startsWith("openai/")) body.put("reasoning_effort", "low");
                JsonNode res = client.post().uri("/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON).body(body)
                        .retrieve().body(JsonNode.class);
                return res.path("choices").path(0).path("message").path("content").asString("")
                        .replaceAll("(?s)<think>.*?</think>", "").trim();
            } catch (RuntimeException e) {
                System.out.println("GROQ FAILED " + m + ": " + e.getMessage());
                last = e;
            }
        }
        throw last;
    }
}