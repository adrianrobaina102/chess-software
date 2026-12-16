package software.ulpgc.chess.infrastructure.service;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.domain.*;
import software.ulpgc.chess.architecture.model.GamePosition;
import software.ulpgc.chess.architecture.ports.in.*;
import software.ulpgc.chess.architecture.ports.out.events.GameObservable;
import software.ulpgc.chess.architecture.ports.out.events.GameObserver;
import software.ulpgc.chess.architecture.ports.out.persistence.FamousGamesProvider;
import software.ulpgc.chess.architecture.ports.out.persistence.GameStore;
import software.ulpgc.chess.architecture.ports.out.serializers.*;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.*;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.*;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.*;
import software.ulpgc.chess.infrastructure.adapters.out.ws.GameEventPayloadSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.ws.GameWebSocketNotifier;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class GameAdapters {
    public final Gson gson = new Gson();
    public final GamePositionSerializer gamePositionSerializer = new FenGamePositionSerializer(new FenBoardSerializer(), new FenStateSerializer());
    public final GamePositionDeserializer gamePositionDeserializer = new FenGamePositionDeserializer(new FenBoardDeserializer(), new FenStateDeserializer());
    public final MoveDeserializer moveDeserializer = new UciMoveDeserializer();
    public final PositionSerializer positionSerializer = new AlgebraicPositionSerializer();
    public final PositionDeserializer positionDeserializer = new AlgebraicPositionDeserializer();
    public final MoveValidator pseudoLegalValidator = new PseudoLegalMoveValidator();
    public final CheckDetector checkDetector = new CheckDetector(pseudoLegalValidator);
    public final MoveValidator moveValidator = new ChessMoveValidator(pseudoLegalValidator, checkDetector);
    public final GameStatusEvaluator gameStatusEvaluator = new GameStatusEvaluator(moveValidator, checkDetector);
    public final GameStore gameStore = new SqlGameStore(openConnection(), new SqliteDialect(), gamePositionSerializer, gamePositionDeserializer);
    public final GameWebSocketNotifier wsNotifier = new GameWebSocketNotifier(new GameEventPayloadSerializer(gson, gamePositionSerializer, gameStatusEvaluator, checkDetector, positionSerializer));
    public final FamousGamesProvider famousGamesProvider = new JsonFamousGamesProvider(gson, "/famous-games.json");
    public final GameObservable gameObservable = new GameObservable() {
        @Override public void notifyObservers(String idGame, GamePosition pos) { gameStore.save(idGame, pos); wsNotifier.notifyObservers(idGame, pos); }
        @Override public void addObserver(String idGame, GameObserver obs) { wsNotifier.addObserver(idGame, obs); }
        @Override public void removeObserver(String idGame, GameObserver obs) { wsNotifier.removeObserver(idGame, obs); }
    };

    public GameAdapters() throws SQLException {}

    private static Connection openConnection() throws SQLException {
        String dbPath = System.getenv().getOrDefault("GAME_DB_PATH", "db/sqlite/game.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) dbFile.getParentFile().mkdirs();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (var stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA busy_timeout=5000");
        }
        return conn;
    }
}
