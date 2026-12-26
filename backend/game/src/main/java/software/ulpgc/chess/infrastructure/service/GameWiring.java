package software.ulpgc.chess.infrastructure.service;

import software.ulpgc.chess.architecture.domain.bot.*;
import software.ulpgc.chess.architecture.model.bot.BotDifficulty;
import software.ulpgc.chess.architecture.operations.board.*;
import software.ulpgc.chess.architecture.operations.game.*;
import software.ulpgc.chess.architecture.ports.in.ChessBot;

import java.util.Map;

public class GameWiring {
    public final GameAdapters adapters;
    public final GetInitialBoardOperation getInitialBoard;
    public final GetGameOperation getGame;
    public final CreateGameOperation createGame;
    public final PlayBotMoveOperation playBotMove;
    public final PlayMoveOperation playMove;
    public final MovePieceOperation movePiece;
    public final GetAvailableMovesOperation getAvailableMoves;
    public final GetGameStatusOperation getGameStatus;
    public final GetFamousGamesOperation getFamousGames;

    public GameWiring(GameAdapters a) {
        this.adapters = a;
        GameEvaluator evaluator = new GameEvaluator(a.gamePositionSerializer, a.gameStatusEvaluator, a.checkDetector, a.positionSerializer);
        this.getInitialBoard = new GetInitialBoardOperation(a.gamePositionSerializer);
        this.getGame = GetGameOperation.builder().gameStore(a.gameStore).evaluator(evaluator).build();
        this.createGame = new CreateGameOperation(a.gamePositionSerializer, a.gameObservable);
        this.playBotMove = new PlayBotMoveOperation(a.gameStore, createBots(a), evaluator, a.wsNotifier);
        this.playMove = PlayMoveOperation.builder().gameStore(a.gameStore).moveDeserializer(a.moveDeserializer).moveValidator(a.moveValidator).gameListener(a.gameObservable).evaluator(evaluator).build();
        this.movePiece = new MovePieceOperation(a.gamePositionDeserializer, a.moveDeserializer, a.gamePositionSerializer, a.moveValidator);
        this.getAvailableMoves = new GetAvailableMovesOperation(a.positionSerializer, a.positionDeserializer, a.moveValidator, a.gamePositionDeserializer);
        this.getGameStatus = new GetGameStatusOperation(a.gamePositionDeserializer, a.gameStatusEvaluator, a.checkDetector, a.positionSerializer);
        this.getFamousGames = new GetFamousGamesOperation(a.famousGamesProvider);
    }

    private Map<BotDifficulty, ChessBot> createBots(GameAdapters a) {
        LegalMoveGenerator moveGen = new LegalMoveGenerator(a.moveValidator);
        PositionEvaluator posEval = new PositionEvaluator(a.checkDetector);
        return Map.of(
                BotDifficulty.VERY_EASY, new RandomChessBot(moveGen),
                BotDifficulty.EASY, new CaptureFirstChessBot(moveGen),
                BotDifficulty.MEDIUM, new GreedyChessBot(moveGen, posEval),
                BotDifficulty.HARD, new MinimaxChessBot(moveGen, posEval, 2),
                BotDifficulty.VERY_HARD, new MinimaxChessBot(moveGen, posEval, 3)
        );
    }
}
