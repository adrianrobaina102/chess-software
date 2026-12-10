package software.ulpgc.chess.architecture.operations.clock;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.input.TickClockInput;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.time.Instant;
import java.util.Optional;

public class TickMatchClockOperation implements Operation<TickClockInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;

    public TickMatchClockOperation(MatchStore store, MatchListener listener) {
        this.store = store;
        this.listener = listener;
    }


    @Override
    public Output<Match> execute(TickClockInput input) {
        if (isInvalid(input)) return Output.badRequest("Missing idMatch");

        return store.findById(input.idMatch())
                .map(match -> processTick(match, input))
                .orElseGet(() -> Output.notFound(""));
    }

    private boolean isInvalid(TickClockInput input) {
        return input == null || input.idMatch() == null || input.idMatch().isBlank() || input.activeSide() == null;
    }

    private Output<Match> processTick(Match match, TickClockInput input) {
        if (match.status() != MatchStatus.PLAYING || match.clock() == null) {
            return Output.conflict("Match is not playing or has no clock");
        }

        Match updated = match
                .withClock(match.clock().tick(input.activeSide(), Instant.now()))
                .withDrawOfferedBy(null);
        store.save(updated);
        listener.onMatchUpdated(updated);
        return Output.ok(updated);
    }

}
