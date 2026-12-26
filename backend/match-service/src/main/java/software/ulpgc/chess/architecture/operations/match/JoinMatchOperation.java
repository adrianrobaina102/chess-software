package software.ulpgc.chess.architecture.operations.match;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.input.JoinMatchInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.time.Instant;
import java.util.Optional;

public class JoinMatchOperation implements Operation<JoinMatchInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;

    public JoinMatchOperation(MatchStore store, MatchListener listener) {
        this.store = store;
        this.listener = listener;
    }

    @Override
    public Output<Match> execute(JoinMatchInput input) {
        if (input == null || isBlank(input.code()) || isBlank(input.blackPlayerId())) {
            return Output.badRequest("Invalid input data");
        }
        Optional<Match> found = store.findByCode(input.code().toUpperCase().trim());
        if (found.isEmpty()) return Output.notFound("Match not found");

        Match match = found.get();
        if (match.status() == MatchStatus.PLAYING && match.hasPlayer(input.blackPlayerId())) {
            return Output.ok(match);
        }
        if (match.status() != MatchStatus.WAITING) return Output.conflict("Match is already full or finished");
        if (match.hasPlayer(input.blackPlayerId())) return Output.conflict("You cannot join your own match");

        MatchClock startedClock = match.clock() != null
                ? new MatchClock(match.clock().whiteRemainingMs(), match.clock().blackRemainingMs(), Instant.now())
                : null;
        Match updated = match.assignPlayer(input.blackPlayerId(), startedClock);
        store.save(updated);
        listener.onMatchUpdated(updated);
        return Output.ok(updated);
    }
}
