package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.service.MatchEndpoints;
import software.ulpgc.chess.infrastructure.service.MatchWiring;
import software.ulpgc.chess.infrastructure.service.WebService;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        MatchWiring wiring = new MatchWiring();
        String id = args.length > 0 ? args[0] : "ms1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7073;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("match_service_v1", id, host, port, consul, new MatchEndpoints(wiring)::register).start();
        System.out.println("Match-service iniciado en http://" + host + ":" + port);
    }
}
