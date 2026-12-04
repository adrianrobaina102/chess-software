package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.FinishMatchInput;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;
import software.ulpgc.chess.architecture.ports.PlayerServiceClient;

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
        if (input.idMatch() == null || input.idMatch().isEmpty()) return Output.notFound("");

        return store.findById(input.idMatch())
                .map(match -> {
                    String outcome = input.winner() != null ? checkOutcome(match.blackPlayerId(), input.winner()) : "DRAW";
                    serviceClient.updateStats(input.idMatch(), outcome);
                    listener.onMatchUpdated(match);
                    return Output.ok(match);
                })
                .orElse(Output.notFound(""));
    }


    private String checkOutcome(String blackPlayerId, String winner) {
        return blackPlayerId.equals(winner) ? "WIN" : "LOSS";
    }
}
