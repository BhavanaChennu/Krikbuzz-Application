package com.krikbuzz.krikbuzz.ai;

import com.krikbuzz.krikbuzz.match.Ball;
import com.krikbuzz.krikbuzz.match.BallRepository;
import com.krikbuzz.krikbuzz.match.Scoreboard;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.function.Predicate;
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
        String q = body.question() == null ? "" : body.question().trim().toLowerCase();
        if (q.isEmpty() || q.length() > 200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Ball last = repo.findTopByMatchIdOrderBySeqDesc(id).orElse(null);
        if (last == null) return Map.of("answer", "No balls have been bowled yet.");
        List<Ball> balls = repo.findByMatchIdAndInningsOrderBySeq(id, last.innings);

        String answer = fromData(q, balls, last);
        return Map.of("answer", answer != null ? answer : fromAi(q, balls, last));
    }

    private String fromData(String q, List<Ball> balls, Ball last) {
        if (has(q, "\\b(will|win|winner|winning|predict\\w*|should|think)\\b")) return REFUSE;
        String batting = last.innings % 2 == 1 ? "India" : "Australia";
        if (has(q, "team|which match|what.*match"))
            return "This is a simulated T20 match, India vs Australia. " + batting + " are batting.";

        String player = player(q, balls);
        if (player != null) return player;

        if (has(q, "(run|strike) ?rate")) {
            if (!has(q, "who|high|best|most")) return score(balls);
            String best = balls.stream().map(b -> b.batter).distinct()
                    .max(Comparator.comparingDouble(n -> strikeRate(balls, n))).orElseThrow();
            return best + " has the highest strike rate: " + strikeRate(balls, best) + ".";
        }
        if (has(q, "wicket|wicet|wiket|wkt")) {
            if (has(q, "most|more|high")) return leader(balls, b -> b.wicket, b -> b.bowler, b -> 1, "wickets");
            if (has(q, "how many")) return "Wickets this innings: " + count(balls, b -> b.wicket) + ".";
            return latest(balls, b -> b.wicket, b -> b.bowler + " took the latest wicket, dismissing " + b.batter);
        }
        if (has(q, "duck")) {
            String ducks = balls.stream().filter(b -> b.wicket).map(b -> b.batter)
                    .filter(n -> runs(balls, n) == 0).collect(Collectors.joining(", "));
            return ducks.isEmpty() ? "Nobody is out for a duck this innings." : "Out for a duck: " + ducks + ".";
        }
        if (has(q, "four|\\b4s?\\b")) {
            if (has(q, "how many")) return "Fours this innings: " + count(balls, b -> b.runs == 4) + ".";
            return latest(balls, b -> b.runs == 4, b -> b.batter + " hit the latest four, off " + b.bowler);
        }
        if (has(q, "six|\\b6e?s?\\b")) {
            if (has(q, "how many")) return "Sixes this innings: " + count(balls, b -> b.runs == 6) + ".";
            return latest(balls, b -> b.runs == 6, b -> b.batter + " hit the latest six, off " + b.bowler);
        }
        if (has(q, "\\bdot")) {
            Predicate<Ball> dot = b -> b.runs == 0 && b.extra == null && !b.wicket;
            if (has(q, "how many")) return "Dot balls this innings: " + count(balls, dot) + ".";
            return latest(balls, dot, b -> "The latest dot ball was bowled by " + b.bowler + " to " + b.batter);
        }
        if (has(q, "top|most (runs|score)|high"))
            return leader(balls, b -> true, b -> b.batter, b -> b.runs, "runs");
        if (has(q, "bowl")) return last.bowler + " bowled the last ball" + at(last) + ".";
        if (has(q, "bat")) return last.batter + " faced the last ball" + at(last) + ".";
        if (has(q, "score|\\bruns?\\b|\\bovers?\\b") && !has(q, "\\b(did|does|by|of)\\b")) return score(balls);
        return null;   // anything else goes to the AI
    }

    private String player(String q, List<Ball> balls) {
        Set<String> words = Set.copyOf(Arrays.asList(q.split("\\W+")));
        String out = balls.stream().flatMap(b -> java.util.stream.Stream.of(b.batter, b.bowler)).distinct()
                .filter(n -> Arrays.stream(n.toLowerCase().split(" ")).anyMatch(words::contains))
                .map(n -> {
                    String text = "";
                    if (balls.stream().anyMatch(b -> b.batter.equals(n)))
                        text += n + " has " + runs(balls, n) + " runs, strike rate " + strikeRate(balls, n) + ". ";
                    if (balls.stream().anyMatch(b -> b.bowler.equals(n)))
                        text += n + " has " + count(balls, b -> b.wicket && b.bowler.equals(n)) + " wickets. ";
                    return text;
                }).collect(Collectors.joining()).trim();
        return out.isEmpty() ? null : out;
    }

    private String fromAi(String q, List<Ball> balls, Ball last) {
        String facts = "India vs Australia, simulated T20.\n" + score(balls)
                + "\nLast ball: " + last.bowler + " to " + last.batter + "\n"
                + balls.stream().map(b -> b.batter).distinct()
                .map(n -> n + ": " + runs(balls, n) + " runs").collect(Collectors.joining("; "));
        try {
            String answer = groq.ask("Answer in one sentence using ONLY the FACTS, numbers as digits. "
                    + "If the facts cannot answer it, reply exactly: CANNOT\nFACTS:\n" + facts, q);
            boolean grounded = NUMBER.matcher(answer).results()
                    .allMatch(n -> NUMBER.matcher(facts).results().anyMatch(f -> f.group().equals(n.group())));
            return answer.isBlank() || answer.contains("CANNOT") || !grounded ? REFUSE : answer;
        } catch (Exception e) {
            return REFUSE;
        }
    }

    private boolean has(String q, String regex) { return Pattern.compile(regex).matcher(q).find(); }

    private String at(Ball b) { return " (over " + (b.overNo - 1) + "." + b.ball + ")"; }

    private long count(List<Ball> balls, Predicate<Ball> test) { return balls.stream().filter(test).count(); }

    private int runs(List<Ball> balls, String name) {
        return balls.stream().filter(b -> b.batter.equals(name)).mapToInt(b -> b.runs).sum();
    }

    private double strikeRate(List<Ball> balls, String name) {
        long faced = count(balls, b -> b.batter.equals(name) && !"wide".equals(b.extra));
        return faced == 0 ? 0 : Math.round(runs(balls, name) * 1000.0 / faced) / 10.0;
    }

    private String latest(List<Ball> balls, Predicate<Ball> test, java.util.function.Function<Ball, String> text) {
        return balls.stream().filter(test).reduce((a, b) -> b)
                .map(b -> text.apply(b) + at(b) + ".").orElse("None yet this innings.");
    }

    private String leader(List<Ball> balls, Predicate<Ball> test, java.util.function.Function<Ball, String> name,
                          java.util.function.ToIntFunction<Ball> value, String unit) {
        var totals = balls.stream().filter(test)
                .collect(Collectors.groupingBy(name, Collectors.summingInt(value)));
        if (totals.isEmpty()) return "No " + unit + " yet this innings.";
        var best = Collections.max(totals.entrySet(), Map.Entry.comparingByValue());
        return best.getKey() + " has the most " + unit + ": " + best.getValue() + ".";
    }

    private String score(List<Ball> balls) {
        Scoreboard s = Scoreboard.of(balls);
        return "Score: " + s.runs + "/" + s.wickets + " in " + s.getOvers() + " overs, run rate " + s.getRunRate() + ".";
    }
}