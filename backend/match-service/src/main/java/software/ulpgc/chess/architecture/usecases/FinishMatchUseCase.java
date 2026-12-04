package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.FinishMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.PlayerServiceClient;

import java.util.Objects;
import java.util.Optional;

public class FinishMatchUseCase implements UseCase<FinishMatchInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;
    private final PlayerServiceClient serviceClient;

    public FinishMatchUseCase(MatchStore store, MatchListener listener, PlayerServiceClient serviceClient) {
        this.store = store;
        this.listener = listener;
        this.serviceClient = serviceClient;
    }

    @Override
    public Output<Match> execute(FinishMatchInput input) {
        if (input == null || input.idMatch() == null || input.idMatch().isBlank()) {
            return Output.badRequest("Match ID is required");
        }

        Optional<Match> found = store.findById(input.idMatch());
        if (found.isEmpty()) {
            return Output.notFound("Match not found");
        }

        Match match = found.get();
        if (match.status() == MatchStatus.FINISHED) {
            return Output.conflict("Match is already finished");
        }

        String winner = input.winner();
        boolean isDraw = winner == null || winner.isBlank();
        if (!isDraw && !Objects.equals(winner, match.whitePlayerId()) && !Objects.equals(winner, match.blackPlayerId())) {
            return Output.badRequest("Winner does not belong to this match");
        }

        updatePlayerStats(match, isDraw ? null : winner);

        Match finishedMatch = new Match(
                match.idMatch(),
                match.code(),
                match.idGame(),
                match.whitePlayerId(),
                match.blackPlayerId(),
                MatchStatus.FINISHED
        );
        store.save(finishedMatch);
        listener.onMatchUpdated(finishedMatch);
        return Output.ok(finishedMatch);
    }

    private void updatePlayerStats(Match match, String winner) {
        if (winner == null) {
            if (match.whitePlayerId() != null) serviceClient.updateStats(match.whitePlayerId(), "DRAW");
            if (match.blackPlayerId() != null) serviceClient.updateStats(match.blackPlayerId(), "DRAW");
            return;
        }
        boolean whiteWon = Objects.equals(winner, match.whitePlayerId());
        if (match.whitePlayerId() != null) {
            serviceClient.updateStats(match.whitePlayerId(), whiteWon ? "WIN" : "LOSS");
        }
        if (match.blackPlayerId() != null) {
            serviceClient.updateStats(match.blackPlayerId(), whiteWon ? "LOSS" : "WIN");
        }
    }
}
