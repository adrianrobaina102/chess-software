package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetAvailableMovesOperation;

public class GetAvailableMovesEndPoint implements EndPoint {

    private final GetAvailableMovesOperation operation;
    private final Context context;
    private final Gson gson;

    public GetAvailableMovesEndPoint(GetAvailableMovesOperation operation, Context context, Gson gson) {
        this.operation = operation;
        this.context = context;
        this.gson = gson;
    }

    @Override
    public void execute() {
        GetAvailableMovesOperation.Input input = new GetAvailableMovesOperation.Input(
                context.queryParam("board"),
                context.queryParam("square")
        );
        this.context.contentType("application/json").result(gson.toJson(operation.execute(input)));
    }
}
