
package com.krikbuzz.krikbuzz.match;

import java.util.List;

public class Scoreboard {

    public int runs, wickets, legalBalls;

    public int striker = 0;
    public int nonStriker = 1;
    public int nextBatter = 2;

    public static Scoreboard of(List<Ball> balls) {

        Scoreboard s = new Scoreboard();

        balls.forEach(s::add);

        return s;
    }

    void add(Ball b) {

        // Total runs include batter runs and extras
        int totalRuns = b.runs + b.extraRuns;

        runs += totalRuns;

        // Wides and no-balls are not legal deliveries
        boolean legal =
                !"wide".equals(b.extra) &&
                        !"noball".equals(b.extra);

        if (legal) {
            legalBalls++;
        }

        // Handle wicket
        if (b.wicket) {

            wickets++;

            // Bring in the next batter if the innings continues
            if (wickets < 10) {
                striker = nextBatter++;
            }

        } else if (totalRuns % 2 != 0) {

            // Rotate strike for odd total runs
            swap();
        }

        // Change strike at the end of every over
        if (legal && legalBalls % 6 == 0) {
            swap();
        }
    }

    private void swap() {

        int temp = striker;
        striker = nonStriker;
        nonStriker = temp;
    }

    public boolean finished() {

        return wickets >= 10 || legalBalls >= 120;
    }

    public String getOvers() {

        return legalBalls / 6 + "." + legalBalls % 6;
    }

    public double getRunRate() {

        return legalBalls == 0
                ? 0
                : Math.round(runs * 600.0 / legalBalls) / 100.0;
    }
}
