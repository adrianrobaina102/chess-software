package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.GameCodeGenerator;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.GameServiceClient;
import software.ulpgc.chess.architecture.ports.MatchListener;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.util.UUID;

public class CreateMatchUseCase implements UseCase<String, Output<Match>> {
    private final MatchStore store;
    private final GameServiceClient client;
    private final MatchListener listener;

    public CreateMatchUseCase(MatchStore store, GameServiceClient client, MatchListener listener) {
        this.store = store;
        this.client = client;
        this.listener = listener;
    }

    @Override
    public Output<Match> execute(String whitePlayerId) {
        if (whitePlayerId == null || whitePlayerId.isBlank()) {
            return Output.badRequest("White player id cannot be null or empty");
        }
        String idMatch = UUID.randomUUID().toString();

        String code;
        do {
            code = GameCodeGenerator.generateCode();
        } while (store.findByCode(code).isPresent());
        Match match = new Match(
                idMatch,
                code,
                client.createGame(),
                whitePlayerId,
                "",
                MatchStatus.WAITING
        );

        store.save(match);
        listener.onMatchUpdated(match);

        return Output.created(match);
    }
}
