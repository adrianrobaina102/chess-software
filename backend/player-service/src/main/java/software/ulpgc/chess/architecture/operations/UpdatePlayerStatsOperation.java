package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.input.UpdateStatsInput;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;

import java.util.Optional;

public class UpdatePlayerStatsOperation implements Operation<UpdateStatsInput, Output<Player>> {
    private final PlayerStore store;

    public UpdatePlayerStatsOperation(PlayerStore store) {
        this.store = store;
    }

    @Override
    public Output<Player> execute(UpdateStatsInput input) {
        if (input == null || input.idPlayer() == null || input.idPlayer().isBlank()) return Output.badRequest("Player ID is required");
        if (input.outcome() == null) return Output.badRequest("Outcome is required");

        Optional<Player> found = store.findById(input.idPlayer())
                .or(() -> store.findByUserId(input.idPlayer()));
        if (found.isEmpty()) return Output.notFound("Player not found: " + input.idPlayer());

        Player updated = found.get().withOutcome(input.outcome());
        store.save(updated);
        return Output.ok(updated);
    }
}
