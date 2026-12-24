package com.krikbuzz.krikbuzz.match;


import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreboardTest {
    private Ball ball(int runs, String extra) {
        Ball b = new Ball();
        b.runs = runs;
        b.extra = extra;
        b.extraRuns = extra == null ? 0 : 1;
        return b;
    }

    @Test
    void wideAddsARunButNotABall() {
        Scoreboard s = Scoreboard.of(List.of(ball(4, null), ball(0, "wide")));
        assertEquals(5, s.runs);
        assertEquals("0.1", s.getOvers());
        assertEquals(30.0, s.getRunRate());
    }

    @Test
    void singleChangesStrike() {
        assertEquals(1, Scoreboard.of(List.of(ball(1, null))).striker);
    }
}