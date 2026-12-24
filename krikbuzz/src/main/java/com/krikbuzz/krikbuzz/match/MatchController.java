package com.krikbuzz.krikbuzz.match;


import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final BallRepository repo;

    public MatchController(BallRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> matches() {
        int innings = repo.findTopByMatchIdOrderBySeqDesc("demo").map(b -> b.innings).orElse(1);
        List<Ball> balls = repo.findByMatchIdAndInningsOrderBySeq("demo", innings);
        long startSeq = balls.isEmpty() ? 0 : balls.get(0).seq;
        return List.of(Map.of("id", "demo", "name", "Simulated Demo Match", "status", "live",
                "innings", innings, "score", Scoreboard.of(balls), "startSeq", startSeq));
    }
    @GetMapping("/{id}/balls")
    public Map<String, List<Ball>> balls(@PathVariable String id,
                                         @RequestParam(defaultValue = "0") long since) {
        return Map.of("balls", repo.findByMatchIdAndSeqGreaterThanOrderBySeq(id, since));
    }
}