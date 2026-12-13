package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.MatchStatus;
import software.ulpgc.chess.architecture.ports.out.MatchStore;

import java.util.function.Function;

public interface Operation<I, O> {
    O execute(I input);

    default O execute() {
        return execute(null);
    }

    default boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    default Output<Match> withMatch(MatchStore store, String idMatch, Function<Match, Output<Match>> action) {
        if (isBlank(idMatch)) {
            return Output.badRequest("Match ID is required");
        }
        return store.findById(idMatch)
                .map(action)
                .orElseGet(() -> Output.notFound("Match not found"));
    }

    default Output<Match> withPlayingMatch(MatchStore store, String idMatch, Function<Match, Output<Match>> action) {
        return withMatch(store, idMatch, match ->
                match.status() != MatchStatus.PLAYING
                        ? Output.conflict("Match is not playing")
                        : action.apply(match)
        );
    }
}
