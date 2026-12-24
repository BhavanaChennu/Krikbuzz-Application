package com.krikbuzz.krikbuzz.ai;

import com.krikbuzz.krikbuzz.match.Ball;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class CommentaryService {
    private final GroqClient groq;
    private final Map<String, List<String>> cache = new ConcurrentHashMap<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Random random = new Random();
    private long nextCall = 0;

    public CommentaryService(GroqClient groq) { this.groq = groq; }

    public String line(Ball b) {   // never waits for the AI
        String outcome = b.wicket ? "a wicket" : "wide".equals(b.extra) ? "a wide"
                : b.extra != null ? "a no-ball" : b.runs == 0 ? "a dot ball" : b.runs + " run(s)";
        var lines = cache.computeIfAbsent(outcome, k -> new CopyOnWriteArrayList<>());

        if (lines.size() < 4 && System.currentTimeMillis() > nextCall) {
            nextCall = System.currentTimeMillis() + 5000;
            worker.submit(() -> generate(outcome, lines));
        }
        String text = lines.isEmpty() ? "{bowler} to {batter}: " + outcome + "."
                : lines.get(random.nextInt(lines.size()));
        return text.replace("{batter}", b.batter).replace("{bowler}", b.bowler);
    }

    private void generate(String outcome, List<String> lines) {
        try {
            String text = groq.ask("Write one plain cricket commentary line under 12 words. "
                            + "Use {batter} and {bowler} for names. State only the result given. "
                            + "Never mention shots, fielders, crowd, ball movement or emotions. No digits.",
                    "Result of the ball: " + outcome);
            String banned = "(?is).*(\\d|field|crowd|drive|flick|smash|sail|boundary|stump|catch).*";
            if (text.contains("{batter}") && text.length() < 120 && !text.matches(banned))
                lines.add(text);
        } catch (Exception ignored) {   // the simple line is used instead
        }
    }
}