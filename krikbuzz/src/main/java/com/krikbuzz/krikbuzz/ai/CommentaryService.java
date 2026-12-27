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
    private final Map<String, Long> tried = new ConcurrentHashMap<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Random random = new Random();
    private long nextCall = 0;

    public CommentaryService(GroqClient groq) { this.groq = groq; }

    public String line(Ball b) {
        String[] words = {"dot ball", "one run", "two runs", "three runs", "four runs", "five runs", "six runs"};
        String outcome = b.wicket ? "wicket" : "wide".equals(b.extra) ? "wide"
                : b.extra != null ? "no-ball" : words[b.runs];
        var lines = cache.computeIfAbsent(outcome, k -> new CopyOnWriteArrayList<>());
        long now = System.currentTimeMillis();
        if (lines.isEmpty() && now > nextCall && now - tried.getOrDefault(outcome, 0L) > 3_600_000) {
            tried.put(outcome, now);
            nextCall = now + 10_000;
            worker.submit(() -> generate(outcome, lines));
        }
        String end = lines.isEmpty() ? outcome + "." : lines.get(random.nextInt(lines.size()));
        return b.bowler + " to " + b.batter + ", " + end;
    }

    private void generate(String outcome, List<String> lines) {
        try {
            String text = groq.ask("Write 4 different endings, one per line, for a cricket commentary sentence "
                    + "that begins 'Bowler to batter, '. Each under 8 words. State only the result, in words. "
                    + "No names, shots or fielders.", "Result: " + outcome);
            for (String row : text.split("\\R")) {
                String end = row.replaceAll("^[\\s\\d.)*\"'-]+|[\"']+$", "");
                if (!end.isBlank() && end.length() < 80
                        && !end.matches("(?i).*(\\d|field|crowd|drive|flick|smash|stump|catch|bowler|batter).*"))
                    lines.add(end);
            }
        } catch (Exception ignored) {
        }
    }
    }
}