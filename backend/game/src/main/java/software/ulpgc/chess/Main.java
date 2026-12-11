package software.ulpgc.chess;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.out.serializers.*;
import software.ulpgc.chess.architecture.ports.out.persistence.*;
import software.ulpgc.chess.architecture.ports.out.events.*;
import software.ulpgc.chess.architecture.operations.game.CreateGameOperation;
import software.ulpgc.chess.architecture.operations.board.GetAvailableMovesOperation;
import software.ulpgc.chess.architecture.operations.board.GetGameStatusOperation;
import software.ulpgc.chess.architecture.operations.game.GetGameOperation;
import software.ulpgc.chess.architecture.operations.board.GetInitialBoardOperation;
import software.ulpgc.chess.architecture.operations.board.MovePieceOperation;
import software.ulpgc.chess.architecture.operations.game.PlayMoveOperation;
import software.ulpgc.chess.architecture.ports.in.BoardDeserializer;
import software.ulpgc.chess.architecture.ports.in.GamePositionDeserializer;
import software.ulpgc.chess.architecture.ports.in.MoveDeserializer;
import software.ulpgc.chess.architecture.ports.in.PositionDeserializer;
import software.ulpgc.chess.architecture.ports.in.StateDeserializer;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.infrastructure.service.WebService;
import software.ulpgc.chess.infrastructure.adapters.in.deserializers.*;
import software.ulpgc.chess.infrastructure.adapters.in.rest.*;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.AlgebraicPositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenGamePositionSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.serializers.FenStateSerializer;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqliteDialect;
import software.ulpgc.chess.infrastructure.adapters.out.persistence.SqlGameStore;
import software.ulpgc.chess.infrastructure.adapters.out.ws.GameWebSocketNotifier;
import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.ChessMoveValidator;
import software.ulpgc.chess.architecture.domain.GameStatusEvaluator;
import software.ulpgc.chess.architecture.domain.PseudoLegalMoveValidator;
import software.ulpgc.chess.architecture.domain.bot.*;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.ports.in.ChessBot;
import software.ulpgc.chess.architecture.operations.game.PlayBotMoveOperation;
import software.ulpgc.chess.infrastructure.adapters.in.rest.PlayBotMoveEndPoint;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws SQLException {
        // 1. Adaptadores compartidos
        BoardSerializer boardSerializer = new FenBoardSerializer();
        BoardDeserializer boardDeserializer = new FenBoardDeserializer();
        StateSerializer stateSerializer = new FenStateSerializer();
        StateDeserializer stateDeserializer = new FenStateDeserializer();
        GamePositionSerializer gamePositionSerializer = new FenGamePositionSerializer(boardSerializer, stateSerializer);
        GamePositionDeserializer gamePositionDeserializer = new FenGamePositionDeserializer(boardDeserializer, stateDeserializer);
        MoveDeserializer moveDeserializer = new UciMoveDeserializer();
        PositionSerializer positionSerializer = new AlgebraicPositionSerializer();
        PositionDeserializer positionDeserializer = new AlgebraicPositionDeserializer();
        MoveValidator pseudoLegalValidator = new PseudoLegalMoveValidator();
        CheckDetector checkDetector = new CheckDetector(pseudoLegalValidator);
        MoveValidator moveValidator = new ChessMoveValidator(pseudoLegalValidator, checkDetector);
        GameStatusEvaluator gameStatusEvaluator = new GameStatusEvaluator(moveValidator, checkDetector);
        String dbPath = System.getenv().getOrDefault("GAME_DB_PATH", "db/sqlite/game.db");
        File dbFile = new File(dbPath);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        GameStore gameStore = new SqlGameStore(connection, new SqliteDialect(), gamePositionSerializer, gamePositionDeserializer);
        Gson gson = new Gson();

        // 2. Casos de uso (Pure DI)
        GetInitialBoardOperation getInitialBoardOperation = new GetInitialBoardOperation(gamePositionSerializer);
        GetGameOperation getGameOperation = GetGameOperation.builder()
                .gameStore(gameStore)
                .serializer(gamePositionSerializer)
                .checkDetector(checkDetector)
                .gameStatusEvaluator(gameStatusEvaluator)
                .positionSerializer(positionSerializer)
                .build();
        GameWebSocketNotifier wsNotifier = new GameWebSocketNotifier(
                gson, gamePositionSerializer, gameStatusEvaluator, checkDetector, positionSerializer
        );
        GameObservable gameObservable = new GameObservable() {
            @Override
            public void notifyObservers(String idGame, software.ulpgc.chess.architecture.model.GamePosition position) {
                gameStore.save(idGame, position);
                wsNotifier.notifyObservers(idGame, position);
            }

            @Override
            public void addObserver(String idGame, GameObserver observer) {
                wsNotifier.addObserver(idGame, observer);
            }

            @Override
            public void removeObserver(String idGame, GameObserver observer) {
                wsNotifier.removeObserver(idGame, observer);
            }
        };
        CreateGameOperation createGameOperation = new CreateGameOperation(gamePositionSerializer, gameObservable);
        LegalMoveGenerator legalMoveGenerator = new LegalMoveGenerator(moveValidator);
        PositionEvaluator positionEvaluator = new PositionEvaluator(checkDetector);
        Map<BotDifficulty, ChessBot> bots = Map.of(
                BotDifficulty.VERY_EASY, new RandomChessBot(legalMoveGenerator),
                BotDifficulty.EASY, new CaptureFirstChessBot(legalMoveGenerator),
                BotDifficulty.MEDIUM, new GreedyChessBot(legalMoveGenerator, positionEvaluator),
                BotDifficulty.HARD, new MinimaxChessBot(legalMoveGenerator, positionEvaluator, 2),
                BotDifficulty.VERY_HARD, new MinimaxChessBot(legalMoveGenerator, positionEvaluator, 3)
        );
        PlayBotMoveOperation playBotMoveOperation = new PlayBotMoveOperation(
                gameStore, bots, gamePositionSerializer, gameStatusEvaluator, checkDetector, positionSerializer, wsNotifier
        );
        PlayMoveOperation playMoveOperation = PlayMoveOperation.builder()
                .gameStatusEvaluator(gameStatusEvaluator)
                .gameStore(gameStore)
                .moveDeserializer(moveDeserializer)
                .moveValidator(moveValidator)
                .gamePositionSerializer(gamePositionSerializer)
                .checkDetector(checkDetector)
                .positionSerializer(positionSerializer)
                .gameListener(gameObservable)
                .build();
        MovePieceOperation movePieceOperation = new MovePieceOperation(gamePositionDeserializer, moveDeserializer, gamePositionSerializer, moveValidator);
        GetAvailableMovesOperation getAvailableMovesOperation = new GetAvailableMovesOperation(
                positionSerializer, positionDeserializer, moveValidator, gamePositionDeserializer
        );
        GetGameStatusOperation getGameStatusOperation = new GetGameStatusOperation(
                gamePositionDeserializer, gameStatusEvaluator, checkDetector, positionSerializer
        );

        String id = args.length > 0 ? args[0] : "g1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7070;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("game_v1", id, host, port, consul, app -> {
            // 4. Endpoints
            app.get("/api/board/initial", context -> {
                new GetInitialBoardEndPoint(getInitialBoardOperation, context).execute();
            });

            app.get("/api/board/move", context -> {
                new MovePieceEndPoint(movePieceOperation, context).execute();
            });

            app.get("/api/board/moves", context -> {
                new GetAvailableMovesEndPoint(getAvailableMovesOperation, context, gson).execute();
            });

            app.get("/api/board/status", context -> {
                new GetGameStatusEndPoint(gson, getGameStatusOperation, context).execute();
            });

            app.post("/api/games", context -> {
                new CreateGameEndPoint(gson, context, createGameOperation).execute();
            });

            app.get("/api/games", context -> {
                new GetGameEndPoint(gson, context, getGameOperation).execute();
            });

            app.post("/api/games/bot-move", context -> {
                new PlayBotMoveEndPoint(gson, context, playBotMoveOperation).execute();
            });

            app.put("/api/games", context -> {
                new UpdateGameEndPoint(gson, context, playMoveOperation).execute();
            });

            app.ws("/ws/games/{id}", ws -> {
                ws.onConnect(ctx -> {
                    ctx.enableAutomaticPings();
                    wsNotifier.register(ctx.pathParam("id"), ctx);
                });
                ws.onClose(ctx -> wsNotifier.unregister(ctx.pathParam("id"), ctx));
            });

        }).start();

        System.out.println("Servidor iniciado:");
        System.out.println(" - AplicaciÃƒÂ³n Web:  http://localhost:7070");
        System.out.println(" - Tablero inicial: http://localhost:7070/api/board/initial");
        System.out.println(" - Mover pieza:     http://localhost:7070/api/board/move?board=...&move=e2e4");
        System.out.println(" - Movimientos:     http://localhost:7070/api/board/moves?board=...&square=e2");
    }

    private static String resolveFrontendPath() {
        if (Files.isDirectory(Path.of("frontend"))) {
            return "frontend";
        }
        if (Files.isDirectory(Path.of("../../frontend"))) {
            return "../../frontend";
        }
        return "frontend";
    }
}
