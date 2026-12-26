package software.ulpgc.chess.architecture.model;

import java.util.List;

public record FamousGame(String id, String title, String white, String black, List<String> moves) {
}
