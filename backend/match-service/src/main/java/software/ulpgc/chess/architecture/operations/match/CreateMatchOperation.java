package software.ulpgc.chess.architecture.operations.match;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;

import software.ulpgc.chess.architecture.domain.GameCodeGenerator;
import software.ulpgc.chess.architecture.model.*;
import software.ulpgc.chess.architecture.model.input.CreateMatchInput;
import software.ulpgc.chess.architecture.ports.out.GameServiceClient;
import software.ulpgc.chess.architecture.ports.out.MatchListener;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class CreateMatchOperation implements Operation<CreateMatchInput, Output<Match>> {
    private final MatchStore store;
    private final GameServiceClient client;
    private final MatchListener listener;

    public CreateMatchOperation(MatchStore store, GameServiceClient client, MatchListener listener) {
        this.store = store;
        this.client = client;
        this.listener = listener;
    }

    @Override
    public Output<Match> execute(CreateMatchInput input) {
        if (input == null || input.whitePlayerId() == null || input.whitePlayerId().isBlank()) {
            return Output.badRequest("White player id cannot be null or empty");
        }
        String idMatch = UUID.randomUUID().toString();

        String code;
        do {
            code = GameCodeGenerator.generateCode();
        } while (store.findByCode(code).isPresent());

        boolean hostPlaysWhite = resolveHostPlaysWhite(input.hostColor());
        Match match = new Match(
                idMatch,
                code,
                client.createGame(),
                hostPlaysWhite ? input.whitePlayerId() : "",
                hostPlaysWhite ? "" : input.whitePlayerId(),
                MatchStatus.WAITING,
                MatchClock.initial(
                        (input.timeControl() == null) ?
                        TimeControl.FIVE_MINUTES :
                        input.timeControl())
        );

        store.save(match);
        listener.onMatchUpdated(match);

        return Output.created(match);
    }

    private boolean resolveHostPlaysWhite(String hostColor) {
        if ("BLACK".equalsIgnoreCase(hostColor)) return false;
        if ("RANDOM".equalsIgnoreCase(hostColor)) return ThreadLocalRandom.current().nextBoolean();
        return true;
    }
}
