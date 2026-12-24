package com.krikbuzz.krikbuzz.match;


import java.util.List;

public class Scoreboard {
    public int runs, wickets, legalBalls;
    public int striker = 0, nonStriker = 1, nextBatter = 2;

    public static Scoreboard of(List<Ball> balls) {
        Scoreboard s = new Scoreboard();
        balls.forEach(s::add);
        return s;
    }

    void add(Ball b) {
        runs += b.runs + b.extraRuns;
        boolean legal = b.extra == null;
        if (legal) legalBalls++;
        if (b.wicket) { wickets++; striker = nextBatter++; }
        else if (b.runs % 2 == 1) swap();
        if (legal && legalBalls % 6 == 0) swap();
    }

    private void swap() { int t = striker;  striker = nonStriker; nonStriker = t; }

    public boolean finished() { return wickets == 10 || legalBalls == 120; }

    public String getOvers() { return legalBalls / 6 + "." + legalBalls % 6; }

    public double getRunRate() {
        return legalBalls == 0 ? 0 : Math.round(runs * 600.0 / legalBalls) / 100.0;
    }
}