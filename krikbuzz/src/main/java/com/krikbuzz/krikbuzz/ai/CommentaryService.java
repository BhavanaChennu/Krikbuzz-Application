
package com.krikbuzz.krikbuzz.ai;

import com.krikbuzz.krikbuzz.match.Ball;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.List;
import java.util.Random;

@Service
public class CommentaryService {

    private final Random random = new Random();

    private final Map<Integer, List<String>> runCommentary = Map.of(
            0, List.of(
                    "no run",
                    "dot ball",
                    "defended safely, no run"
            ),
            1, List.of(
                    "takes a single",
                    "one run",
                    "quick single"
            ),
            2, List.of(
                    "comes back for two",
                    "two runs",
                    "excellent running between the wickets"
            ),
            3, List.of(
                    "three runs",
                    "they run three",
                    "excellent running, three taken"
            ),
            4, List.of(
                    "FOUR! Beautiful boundary",
                    "finds the boundary for four",
                    "cracked away for FOUR"
            ),
            6, List.of(
                    "SIX! What a hit",
                    "massive six",
                    "clears the boundary for SIX"
            )
    );

    public String line(Ball b) {

        String result;

        if (b.wicket) {
            result = "WICKET! The batter is dismissed";
        }
        else if ("wide".equals(b.extra)) {
            result = "Wide ball. " + b.extraRuns
                    + " extra run(s)";
        }
        else if ("noball".equals(b.extra)) {
            result = "No-ball. " +
                    (b.runs > 0
                            ? b.runs + " run(s) off the bat"
                            : "No runs off the bat");
        }
        else {
            List<String> options = runCommentary.get(b.runs);

            if (options == null) {
                result = b.runs + " runs";
            } else {
                result = options.get(random.nextInt(options.size()));
            }
        }

        return b.bowler + " to " + b.batter + ", " + result;
    }
}
