package com.krikbuzz.krikbuzz.ai;

import com.krikbuzz.krikbuzz.match.Ball;
import com.krikbuzz.krikbuzz.match.BallRepository;
import com.krikbuzz.krikbuzz.match.Scoreboard;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class AskController {
    record Request(String question) {}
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
        return Map.of("answer", answer(id, q));
    }

    private String answer(String id, String q) {
        var last = repo.findTopByMatchIdOrderBySeqDesc(id).orElse(null);
        if (last == null) return "No balls have been bowled yet.";
        List<Ball> balls = repo.findByMatchIdAndInningsOrderBySeq(id, last.innings);
        Scoreboard s = Scoreboard.of(balls);
        var runs = balls.stream().collect(Collectors.groupingBy(b -> b.batter, Collectors.summingInt(b -> b.runs)));
        var wickets = balls.stream().collect(Collectors.groupingBy(b -> b.bowler, Collectors.summingInt(b -> b.wicket ? 1 : 0)));

        return switch (intent(q)) {
            case "TOP_SCORER" -> "Top scorer this innings: " + top(runs, "runs");
            case "TOP_BOWLER" -> s.wickets == 0 ? "No wickets yet this innings." : "Most wickets this innings: " + top(wickets, "wickets");
            case "SCORE" -> "Score: " + s.runs + "/" + s.wickets + " in " + s.getOvers() + " overs, run rate " + s.getRunRate() + ".";
            case "FOURS" -> "Fours this innings: " + balls.stream().filter(b -> b.runs == 4).count();
            case "SIXES" -> "Sixes this innings: " + balls.stream().filter(b -> b.runs == 6).count();
            case "PLAYER" -> player(q, runs, wickets);
            case "BATTING" -> "Last ball: " + last.bowler + " to " + last.batter + (last.wicket ? ", who was out." : ".");
            default -> "I can't answer that from this innings' data.";
        };
    }

    private String intent(String q) {
        try {
            return groq.ask("Classify a question about the CURRENT cricket innings. Reply with one label only: "
                    + "TOP_SCORER, TOP_BOWLER, SCORE (runs, wickets, overs or run rate), FOURS (team total), "
                    + "SIXES (team total), PLAYER (one named player's runs or wickets), "
                    + "BATTING (who is batting or bowling now), OTHER (anything else, "
                    + "including predictions, past innings or opinions).", q).toUpperCase();
        } catch (Exception e) {   // simple fallback if the AI is down
            return q.contains("top scorer") ? "TOP_SCORER" : q.equals("what is the score?") ? "SCORE" : "OTHER";
        }
    }

    private String top(Map<String, Integer> map, String unit) {
        int best = Collections.max(map.values());
        return map.entrySet().stream().filter(e -> e.getValue() == best).map(Map.Entry::getKey)
                .collect(Collectors.joining(", ")) + " with " + best + " " + unit + ".";
    }

    private String player(String q, Map<String, Integer> runs, Map<String, Integer> wickets) {
        var out = new ArrayList<String>();
        runs.forEach((n, v) -> { if (named(q, n)) out.add(n + " has " + v + " runs."); });
        wickets.forEach((n, v) -> { if (named(q, n)) out.add(n + " has " + v + " wickets."); });
        return out.isEmpty() ? "I have no data for that player in this innings." : String.join(" ", out);
    }

    private boolean named(String q, String name) {
        return Arrays.stream(name.toLowerCase().split(" ")).anyMatch(q::contains);
    }
}