package software.ulpgc.chess.architecture.operations.match;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;

import software.ulpgc.chess.architecture.model.input.JoinMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchClock;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.time.Instant;
import java.util.Objects;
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
        if (input == null || input.code() == null || input.blackPlayerId() == null) {
            return Output.badRequest("Invalid input data");
        }

        Optional<Match> optionalMatch = store.findByCode(input.code().toUpperCase().trim());
        if (optionalMatch.isEmpty()) {
            return Output.notFound("Match not found");
        }

        Match match = optionalMatch.get();
        if (isParticipantReconnecting(match, input.blackPlayerId())) {
            return Output.ok(match);
        }

        Optional<Output<Match>> validationError = validateJoin(match, input.blackPlayerId());
        if (validationError.isPresent()) {
            return validationError.get();
        }

        MatchClock startedClock = match.clock() != null
                ? new MatchClock(match.clock().whiteRemainingMs(), match.clock().blackRemainingMs(), Instant.now())
                : null;
        boolean whiteSlotOpen = match.whitePlayerId() == null || match.whitePlayerId().isBlank();
        String whiteId = whiteSlotOpen ? input.blackPlayerId() : match.whitePlayerId();
        String blackId = whiteSlotOpen ? match.blackPlayerId() : input.blackPlayerId();
        Match updatedMatch = new Match(
                match.idMatch(),
                match.code(),
                match.idGame(),
                whiteId,
                blackId,
                MatchStatus.PLAYING,
                startedClock
        );
        store.save(updatedMatch);
        listener.onMatchUpdated(updatedMatch);

        return Output.ok(updatedMatch);
    }

    private boolean isParticipantReconnecting(Match match, String playerId) {
        return match.status() == MatchStatus.PLAYING
                && (Objects.equals(playerId, match.whitePlayerId()) || Objects.equals(playerId, match.blackPlayerId()));
    }

    private Optional<Output<Match>> validateJoin(Match match, String joiningPlayerId) {
        if (match.status() != MatchStatus.WAITING) {
            return Optional.of(Output.conflict("Match is already full or finished"));
        }
        if (Objects.equals(joiningPlayerId, match.whitePlayerId())
                || Objects.equals(joiningPlayerId, match.blackPlayerId())) {
            return Optional.of(Output.conflict("You cannot join your own match"));
        }
        return Optional.empty();
    }
}
