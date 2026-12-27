package com.krikbuzz.krikbuzz.simulator;

import com.krikbuzz.krikbuzz.match.Ball;
import com.krikbuzz.krikbuzz.match.BallRepository;
import com.krikbuzz.krikbuzz.realtime.MatchHub;
import com.krikbuzz.krikbuzz.match.Scoreboard;
import com.krikbuzz.krikbuzz.ai.CommentaryService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@EnableScheduling
public class Simulator {
    private static final String[][] BATTERS = {
            {"Rohit Sharma", "Shubman Gill", "Virat Kohli", "Suryakumar Yadav", "Rishabh Pant", "Hardik Pandya",
                    "Ravindra Jadeja", "Axar Patel", "Kuldeep Yadav", "Arshdeep Singh", "Jasprit Bumrah"},
            {"Travis Head", "Mitchell Marsh", "Steve Smith", "Glenn Maxwell", "Marcus Stoinis", "Tim David",
                    "Josh Inglis", "Pat Cummins", "Mitchell Starc", "Adam Zampa", "Josh Hazlewood"}};
    private static final String[][] BOWLERS = {
            {"Mitchell Starc", "Josh Hazlewood", "Pat Cummins", "Adam Zampa", "Nathan Ellis"},
            {"Jasprit Bumrah", "Mohammed Siraj", "Arshdeep Singh", "Kuldeep Yadav", "Axar Patel"}};
    private static final int[] RUNS = {0, 0, 0, 0, 1, 1, 1, 1, 1, 2, 2, 3, 4, 4, 6};

    private final BallRepository repo;
    private final MatchHub hub;
    private final CommentaryService commentary;
    private final Random random = new Random();

    public Simulator(BallRepository repo, MatchHub hub, CommentaryService commentary) {
        this.repo = repo;
        this.hub = hub;
        this.commentary = commentary;
    }

    @Scheduled(fixedRate = 2000)
    public synchronized Ball bowl() {
        Ball last = repo.findTopByMatchIdOrderBySeqDesc("demo").orElse(null);
        int innings = last == null ? 1 : last.innings;
        Scoreboard s = Scoreboard.of(repo.findByMatchIdAndInningsOrderBySeq("demo", innings));
        if (s.finished()) {
            innings++;
            s = new Scoreboard();
        }

        Ball b = new Ball();
        b.matchId = "demo";
        b.seq = last == null ? 1 : last.seq + 1;
        b.innings = innings;
        b.overNo = s.legalBalls / 6 + 1;
        b.ball = s.legalBalls % 6 + 1;
        int team = (innings - 1) % 2;
        b.batter = BATTERS[team][s.striker];
        b.bowler = BOWLERS[team][(b.overNo - 1) % 5];

        int chance = random.nextInt(100);

        b.runs = 0;
        b.extraRuns = 0;
        b.extra = null;
        b.wicket = false;

        if (chance < 4) {
            b.extra = "wide";
            b.extraRuns = 1;
        }
        else if (chance < 6) {
            b.extra = "noball";
            b.extraRuns = 1;
        }
        else if (chance < 11) {
            b.wicket = true;
        }
        else {
            b.runs = RUNS[random.nextInt(RUNS.length)];
        }

        b.commentary = commentary.line(b);
        hub.publish(b);
        return b;
    }
}