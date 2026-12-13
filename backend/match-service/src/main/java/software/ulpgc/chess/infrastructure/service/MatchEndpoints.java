package software.ulpgc.chess.infrastructure.service;

import io.javalin.Javalin;
import software.ulpgc.chess.infrastructure.adapters.in.rest.*;

public class MatchEndpoints {
    private final MatchWiring wiring;

    public MatchEndpoints(MatchWiring wiring) {
        this.wiring = wiring;
    }

    public void register(Javalin app) {
        new CreateMatchEndPoint(wiring.createMatch, wiring.gson).execute(app);
        new JoinMatchEndPoint(wiring.gson, wiring.joinMatch).execute(app);
        new GetMatchEndPoint(wiring.getMatch, wiring.gson).execute(app);
        new GetMatchHistoryEndPoint(wiring.getMatchHistory, wiring.gson).execute(app);
        new FinishMatchEndPoint(wiring.finishMatch, wiring.gson).execute(app);
        new TickMatchClockEndPoint(wiring.tickClock, wiring.gson).execute(app);
        new OfferDrawEndPoint(wiring.offerDraw, wiring.gson).execute(app);
        new RespondDrawEndPoint(wiring.respondDraw, wiring.gson).execute(app);
        app.ws("/ws/matches/{id}", ws -> {
            ws.onConnect(ctx -> {
                ctx.enableAutomaticPings();
                wiring.wsNotifier.register(ctx.pathParam("id"), ctx);
            });
            ws.onClose(ctx -> wiring.wsNotifier.unregister(ctx.pathParam("id"), ctx));
        });
    }
}
