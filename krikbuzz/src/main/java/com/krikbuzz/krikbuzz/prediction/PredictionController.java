package com.krikbuzz.krikbuzz.prediction;

import com.krikbuzz.krikbuzz.auth.UserRepository;
import com.krikbuzz.krikbuzz.match.*;
import com.krikbuzz.krikbuzz.realtime.MatchHub;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matches/{id}")
public class PredictionController {
    record Request(int innings, int over, String bucket) {}
    private static final List<String> BUCKETS = List.of("0-5", "6-10", "11+");

    private final PredictionRepository predictions;
    private final BallRepository balls;
    private final UserRepository users;
    private final MatchHub hub;

    public PredictionController(PredictionRepository predictions, BallRepository balls,
                                UserRepository users, MatchHub hub) {
        this.predictions = predictions;
        this.balls = balls;
        this.users = users;
        this.hub = hub;
    }

    // the only over that can be predicted: {innings, over}
    private int[] nextOver(String matchId) {
        Ball last = balls.findTopByMatchIdOrderBySeqDesc(matchId).orElse(null);
        if (last == null) return new int[]{1, 1};
        Scoreboard s = Scoreboard.of(balls.findByMatchIdAndInningsOrderBySeq(matchId, last.innings));
        if (s.finished() || last.overNo == 20) return new int[]{last.innings + 1, 1};
        return new int[]{last.innings, last.overNo + 1};
    }

    @GetMapping("/predictions/open")
    public Map<String, Object> open(@PathVariable String id, Principal me) {
        int[] next = nextOver(id);
        String mine = predictions.findByUserIdAndMatchIdAndInningsAndOverNo(
                Long.valueOf(me.getName()), id, next[0], next[1]).map(p -> p.bucket).orElse("");
        return Map.of("innings", next[0], "over", next[1], "mine", mine);
    }

    @PostMapping("/predictions")
    public Prediction predict(@PathVariable String id, @RequestBody Request body, Principal me) {
        if (body.bucket() == null || !BUCKETS.contains(body.bucket()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid bucket");
        synchronized (hub) {   // no ball can be published while we check the lock
            int[] next = nextOver(id);
            if (body.innings() != next[0] || body.over() != next[1])
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Over is locked or not open");
            Long userId = Long.valueOf(me.getName());
            if (predictions.findByUserIdAndMatchIdAndInningsAndOverNo(
                    userId, id, next[0], next[1]).isPresent())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Already predicted");
            Prediction p = new Prediction();
            p.userId = userId;
            p.matchId = id;
            p.innings = next[0];
            p.overNo = next[1];
            p.bucket = body.bucket();
            return predictions.save(p);
        }
    }

    private void score(Prediction p) {
        Ball last = balls.findTopByMatchIdOrderBySeqDesc(p.matchId).orElse(null);
        if (last == null) return;
        List<Ball> innings = balls.findByMatchIdAndInningsOrderBySeq(p.matchId, p.innings);
        List<Ball> over = innings.stream().filter(b -> b.overNo == p.overNo).toList();
        if (over.isEmpty()) return;
        boolean done = over.stream().filter(b -> b.extra == null).count() == 6
                || Scoreboard.of(innings).finished()
                || last.innings > p.innings
                || (last.innings == p.innings && last.overNo > p.overNo);
        if (!done) return;
        int runs = over.stream().mapToInt(b -> b.runs + b.extraRuns).sum();
        int actual = runs <= 5 ? 0 : runs <= 10 ? 1 : 2;
        int gap = Math.abs(BUCKETS.indexOf(p.bucket) - actual);
        p.points = gap == 0 ? 10 : gap == 1 ? 3 : 0;
        predictions.save(p);
    }

    // every minute: save points, then remove balls older than the latest 3,000
    @Scheduled(fixedRate = 60_000)
    public void cleanUp() {
        predictions.findByMatchId("demo").stream()
                .filter(p -> p.points == null).forEach(this::score);
        balls.findTopByMatchIdOrderBySeqDesc("demo")
                .ifPresent(b -> balls.deleteByMatchIdAndSeqLessThan("demo", b.seq - 3000));
    }

    @GetMapping("/leaderboard")
    public Map<String, Object> leaderboard(@PathVariable String id) {
        List<Prediction> all = predictions.findByMatchId(id);
        all.stream().filter(p -> p.points == null).forEach(this::score);
        var totals = all.stream().collect(Collectors.groupingBy(p -> p.userId,
                Collectors.summingInt(p -> p.points == null ? 0 : p.points)));
        var rows = totals.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10)
                .map(e -> Map.of("userId", e.getKey(), "points", e.getValue(),
                        "name", users.findById(e.getKey()).map(u -> u.name).orElse("Fan")))
                .toList();
        return Map.of("leaderboard", rows);
    }
}