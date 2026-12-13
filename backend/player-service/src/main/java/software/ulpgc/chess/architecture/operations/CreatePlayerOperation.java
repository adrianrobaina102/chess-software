package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.input.CreatePlayerInput;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Stats;
import software.ulpgc.chess.architecture.ports.out.PlayerStore;

import java.util.UUID;

public class CreatePlayerOperation implements Operation<CreatePlayerInput, Output<Player>> {
    private final PlayerStore playerStore;

    public CreatePlayerOperation(PlayerStore playerStore) {
        this.playerStore = playerStore;
    }

    @Override
    public Output<Player> execute(CreatePlayerInput input) {
        if (input == null || input.idUser() == null || input.idUser().isBlank()) {
            return Output.badRequest("User ID is required");
        }
        if (input.nickname() == null || input.nickname().isBlank()) {
            return Output.badRequest("Nickname is required");
        }
        if (playerStore.findByUserId(input.idUser()).isPresent()) {
            return Output.conflict("Player already exists for user: " + input.idUser());
        }
        Player player = new Player(
                UUID.randomUUID().toString(),
                input.idUser(),
                input.nickname(),
                Stats.empty()
        );
        playerStore.save(player);
        return Output.created(player);
    }
}
