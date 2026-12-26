package software.ulpgc.chess.architecture.operations.game;

import software.ulpgc.chess.architecture.model.FamousGame;
import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.ports.out.persistence.FamousGamesProvider;

import java.util.ArrayList;
import java.util.List;

public class GetFamousGamesOperation implements Operation<Void, List<FamousGame>> {
    private final FamousGamesProvider provider;

    public GetFamousGamesOperation(FamousGamesProvider provider) {
        this.provider = provider;
    }

    @Override
    public List<FamousGame> execute(Void input) {
        return provider.loadAll();
    }
}
