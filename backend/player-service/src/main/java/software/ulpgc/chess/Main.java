package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.service.PlayerWiring;
import software.ulpgc.chess.infrastructure.service.WebService;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        PlayerWiring wiring = new PlayerWiring();
        String id = args.length > 0 ? args[0] : "ps1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7072;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        new WebService("player_service_v1", id, host, port, consul, wiring::registerEndpoints).start();
        System.out.println("Player-service iniciado en http://" + host + ":" + port);
    }
}
