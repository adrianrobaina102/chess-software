package software.ulpgc.chess.architecture.operations.match;

import software.ulpgc.chess.architecture.operations.Operation;
import software.ulpgc.chess.architecture.operations.Output;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.util.List;

public class GetMatchHistoryOperation implements Operation<String, Output<List<Match>>>{
    private final MatchStore store;

    public GetMatchHistoryOperation(MatchStore store) {
        this.store = store;
    }

    @Override
    public Output<List<Match>> execute(String playerId) {
        if (playerId == null || playerId.isBlank()) return Output.badRequest("Player ID is required");
        return Output.ok(store.findByPlayerId(playerId));
    }
}
