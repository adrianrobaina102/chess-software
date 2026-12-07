package software.ulpgc.chess.infrastructure.adapters.in.rest;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.operations.board.GetGameStatusOperation;

public class GetGameStatusEndPoint implements EndPoint{
    private final Gson gson;
    private final GetGameStatusOperation operation;
    private final Context context;
    public GetGameStatusEndPoint(Gson gson, GetGameStatusOperation operation, Context context) {
        this.gson = gson;
        this.operation = operation;
        this.context = context;
    }

    @Override
    public void execute() {
        String input = this.context.queryParam("board");
        this.context.contentType("application/json").result(gson.toJson(operation.execute(input)));
    }
}
