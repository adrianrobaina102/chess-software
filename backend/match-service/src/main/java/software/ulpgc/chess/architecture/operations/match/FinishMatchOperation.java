package software.ulpgc.chess.architecture.operations.match;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.model.input.FinishMatchInput;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;
import software.ulpgc.chess.architecture.ports.out.PlayerServiceClient;

import java.util.Objects;

public class FinishMatchOperation implements Operation<FinishMatchInput, Output<Match>> {
    private final MatchStore store;
    private final MatchListener listener;
    private final PlayerServiceClient serviceClient;

    public FinishMatchOperation(MatchStore store, MatchListener listener, PlayerServiceClient serviceClient) {
        this.store = store;
        this.listener = listener;
        this.serviceClient = serviceClient;
    }

    @Override
    public Output<Match> execute(FinishMatchInput input) {
        if (input == null) return Output.badRequest("Match ID is required");
        return withMatch(store, input.idMatch(), match -> finish(match, input.winner()));
    }

    private Output<Match> finish(Match match, String winner) {
        if (match.status() == MatchStatus.FINISHED) return Output.conflict("Match is already finished");
        boolean isDraw = isBlank(winner);
        if (!isDraw && !match.hasPlayer(winner)) return Output.badRequest("Winner does not belong to this match");

        updatePlayerStats(match, isDraw ? null : winner);
        Match finished = match.withStatus(MatchStatus.FINISHED);
        store.save(finished);
        listener.onMatchUpdated(finished);
        return Output.ok(finished);
    }

    private void updatePlayerStats(Match match, String winner) {
        if (winner == null) {
            notifyStat(match.whitePlayerId(), "DRAW");
            notifyStat(match.blackPlayerId(), "DRAW");
            return;
        }
        boolean whiteWon = Objects.equals(winner, match.whitePlayerId());
        notifyStat(match.whitePlayerId(), whiteWon ? "WIN" : "LOSS");
        notifyStat(match.blackPlayerId(), whiteWon ? "LOSS" : "WIN");
    }

    private void notifyStat(String playerId, String outcome) {
        if (playerId != null) serviceClient.updateStats(playerId, outcome);
    }
}
