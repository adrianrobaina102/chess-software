package software.ulpgc.chess.architecture.operations.clock;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.input.TickClockInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.time.Instant;

public class TickMatchClockOperation implements Operation<TickClockInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;

    public TickMatchClockOperation(MatchStore store, MatchListener listener) {
        this.store = store;
        this.listener = listener;
    }

    @Override
    public Output<Match> execute(TickClockInput input) {
        if (input == null || input.activeSide() == null) {
            return Output.badRequest("Missing idMatch or activeSide");
        }
        return withPlayingMatch(store, input.idMatch(), match -> processTick(match, input));
    }

    private Output<Match> processTick(Match match, TickClockInput input) {
        if (match.clock() == null) {
            return Output.conflict("Match has no clock");
        }
        Match updated = match
                .withClock(match.clock().tick(input.activeSide(), Instant.now()))
                .withDrawOfferedBy(null);
        store.save(updated);
        listener.onMatchUpdated(updated);
        return Output.ok(updated);
    }
}
