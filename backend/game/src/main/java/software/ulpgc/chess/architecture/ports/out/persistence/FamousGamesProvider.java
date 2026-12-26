package software.ulpgc.chess.architecture.ports.out.persistence;

import software.ulpgc.chess.architecture.model.FamousGame;

import java.util.List;

public interface FamousGamesProvider {
    List<FamousGame> loadAll();
}
