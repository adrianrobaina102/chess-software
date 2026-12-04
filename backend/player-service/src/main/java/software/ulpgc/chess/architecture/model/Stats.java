package software.ulpgc.chess.architecture.model;

import java.util.Map;
import java.util.function.Function;

public record Stats(int wins, int draws, int losses) {

    private static final Map<MatchOutcome, Function<Stats, Stats>> UPDATERS = Map.of(
            MatchOutcome.WIN,  s -> new Stats(s.wins() + 1, s.draws(), s.losses()),
            MatchOutcome.DRAW, s -> new Stats(s.wins(), s.draws() + 1, s.losses()),
            MatchOutcome.LOSS, s -> new Stats(s.wins(), s.draws(), s.losses() + 1)
    );

    public static Stats empty() {
        return new Stats(0, 0, 0);
    }

    public Stats apply(MatchOutcome outcome) {
        return UPDATERS.get(outcome).apply(this);
    }
}
