package com.krikbuzz.krikbuzz.ai;

import com.krikbuzz.krikbuzz.match.Ball;
import com.krikbuzz.krikbuzz.match.BallRepository;
import com.krikbuzz.krikbuzz.match.Scoreboard;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
public class AskController {
    record Request(String question) {}
    private static final String REFUSE = "I can't answer that from this innings' data.";
    private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)?");

    private final BallRepository repo;
    private final GroqClient groq;

    public AskController(BallRepository repo, GroqClient groq) {
        this.repo = repo;
        this.groq = groq;
    }

    @PostMapping("/api/matches/{id}/ask")
    public Map<String, String> ask(@PathVariable String id, @RequestBody Request body) {
        String q = body.question() == null ? "" : body.question().trim();
        if (q.isEmpty() || q.length() > 200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

        var last = repo.findTopByMatchIdOrderBySeqDesc(id).orElse(null);
        if (last == null) return Map.of("answer", "No balls have been bowled yet.");
        List<Ball> balls = repo.findByMatchIdAndInningsOrderBySeq(id, last.innings);
        String quick = quick(q.toLowerCase(), balls, last);
        if (quick != null) return Map.of("answer", quick);
        String facts = facts(balls, last);

        try {
            String answer = groq.ask("You answer questions about a simulated cricket innings using ONLY the FACTS. "
                    + "Reply in one full, friendly sentence and write numbers as digits. If the facts cannot answer it, "
                    + "or it asks for a prediction, opinion or rating, reply exactly: CANNOT\nFACTS:\n" + facts, q);
            boolean grounded = NUMBER.matcher(answer).results()
                    .allMatch(n -> NUMBER.matcher(facts).results().anyMatch(f -> f.group().equals(n.group())));
            if (answer.isBlank() || answer.contains("CANNOT") || !grounded) return Map.of("answer", REFUSE);
            return Map.of("answer", answer);
        } catch (Exception e) {
            return Map.of("answer", "AI is unavailable right now. " + score(balls));
        }
    }

    private String score(List<Ball> balls) {
        Scoreboard s = Scoreboard.of(balls);
        return "Score: " + s.runs + "/" + s.wickets + " in " + s.getOvers() + " overs, run rate " + s.getRunRate() + ".";
    }

    private String quick(String q, List<Ball> balls, Ball last) {
        boolean namesPlayer = balls.stream().flatMap(b -> java.util.stream.Stream.of(b.batter, b.bowler))
                .flatMap(n -> Arrays.stream(n.toLowerCase().split(" "))).anyMatch(q::contains);
        if (namesPlayer || q.contains("will")) return null;
        String at = " (at over " + (last.overNo - 1) + "." + last.ball + ")";
        if (q.contains("batting")) return last.batter + " was batting on the last ball" + at + ".";
        if (q.contains("bowling")) return last.bowler + " bowled the last ball" + at + ".";
        if (q.contains("top scorer") || q.contains("highest")) {
            var runs = balls.stream().collect(Collectors.groupingBy(b -> b.batter, Collectors.summingInt(b -> b.runs)));
            var top = Collections.max(runs.entrySet(), Map.Entry.comparingByValue());
            return top.getKey() + " has the most runs: " + top.getValue() + at + ".";
        }
        if (q.contains("run rate") || q.contains("score")) return score(balls) + at;
        return null;
    }

    private String facts(List<Ball> balls, Ball last) {
        var out = new StringBuilder(score(balls));
        out.append("\nLast ball: ").append(last.bowler).append(" bowled to ").append(last.batter)
                .append(". They are the current bowler and batter.");

        balls.stream().collect(Collectors.groupingBy(b -> b.batter, LinkedHashMap::new, Collectors.toList()))
                .forEach((name, list) -> {
                    int runs = list.stream().mapToInt(b -> b.runs).sum();
                    long faced = list.stream().filter(b -> !"wide".equals(b.extra)).count();
                    out.append("\nBatter ").append(name).append(": runs ").append(runs)
                            .append(", balls ").append(faced)
                            .append(", strike rate ").append(faced == 0 ? 0 : Math.round(runs * 1000.0 / faced) / 10.0)
                            .append(", fours ").append(list.stream().filter(b -> b.runs == 4).count())
                            .append(", sixes ").append(list.stream().filter(b -> b.runs == 6).count())
                            .append(list.stream().anyMatch(b -> b.wicket) ? ", out" : ", not out");
                });
        balls.stream().collect(Collectors.groupingBy(b -> b.bowler, LinkedHashMap::new, Collectors.toList()))
                .forEach((name, list) -> out.append("\nBowler ").append(name)
                        .append(": wickets ").append(list.stream().filter(b -> b.wicket).count())
                        .append(", runs given ").append(list.stream().mapToInt(b -> b.runs + b.extraRuns).sum())
                        .append(", legal balls ").append(list.stream().filter(b -> b.extra == null).count()));

        balls.stream().filter(b -> b.wicket).reduce((a, b) -> b).ifPresent(b -> out
                .append("\nLatest wicket: ").append(b.bowler).append(" dismissed ").append(b.batter));
        return out.toString();
    }
}