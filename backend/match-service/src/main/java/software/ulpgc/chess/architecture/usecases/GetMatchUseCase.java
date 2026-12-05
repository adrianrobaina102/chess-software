package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchStore;

import java.util.Optional;

public class GetMatchUseCase implements UseCase<String, Output<Match>>{
    private final MatchStore store;

    public GetMatchUseCase(MatchStore store) {
        this.store = store;
    }

    @Override
    public Output<Match> execute(String idOrCode) {
        if (idOrCode == null || idOrCode.isBlank()) {
            return Output.badRequest("Match identifier cannot be null or empty");
        }

        String cleanInput = idOrCode.trim();

        return store.findById(cleanInput)
                .or(() -> store.findByCode(cleanInput.toUpperCase()))
                .map(Output::ok)
                .orElseGet(() -> Output.notFound("Match not found: " + cleanInput));
    }

}
