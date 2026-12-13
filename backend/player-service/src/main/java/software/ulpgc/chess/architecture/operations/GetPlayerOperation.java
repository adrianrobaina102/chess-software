package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;

public class GetPlayerOperation implements Operation<String, Output<Player>> {
    private final PlayerStore playerStore;

    public GetPlayerOperation(PlayerStore playerStore) {
        this.playerStore = playerStore;
    }

    @Override
    public Output<Player> execute(String idOrUserId) {
        if (idOrUserId == null || idOrUserId.isBlank()) {
            return Output.badRequest("Player ID is required");
        }
        return playerStore.findById(idOrUserId)
                .or(() -> playerStore.findByUserId(idOrUserId))
                .map(Output::ok)
                .orElseGet(() -> Output.notFound("Player not found: " + idOrUserId));
    }
}
